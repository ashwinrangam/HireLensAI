package com.hirelens.candidate.service;

import com.hirelens.auth.security.AuthenticatedUser;
import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.dto.ResumeDto;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.Resume;
import com.hirelens.candidate.entity.ResumeParsedStatus;
import com.hirelens.candidate.exception.ObjectStorageException;
import com.hirelens.candidate.exception.ResumeQueuePublishException;
import com.hirelens.candidate.queue.ResumeParsingJobMessage;
import com.hirelens.candidate.queue.ResumeParsingQueuePublisher;
import com.hirelens.candidate.repository.ResumeRepository;
import com.hirelens.candidate.storage.ObjectStorageService;
import com.hirelens.candidate.storage.StoredObjectReference;
import com.hirelens.candidate.validation.ResumeUploadValidator;
import com.hirelens.candidate.validation.ResumeUploadValidator.ValidatedResumeFile;
import com.hirelens.common.exception.NotFoundException;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeService.class);

    private final ResumeRepository resumeRepository;
    private final CandidateContextService candidateContextService;
    private final ResumeUploadValidator uploadValidator;
    private final ObjectStorageService objectStorageService;
    private final ResumeParsingQueuePublisher parsingQueuePublisher;
    private final ResumeStorageProperties properties;

    public ResumeService(
            ResumeRepository resumeRepository,
            CandidateContextService candidateContextService,
            ResumeUploadValidator uploadValidator,
            ObjectStorageService objectStorageService,
            ResumeParsingQueuePublisher parsingQueuePublisher,
            ResumeStorageProperties properties) {
        this.resumeRepository = resumeRepository;
        this.candidateContextService = candidateContextService;
        this.uploadValidator = uploadValidator;
        this.objectStorageService = objectStorageService;
        this.parsingQueuePublisher = parsingQueuePublisher;
        this.properties = properties;
    }

    @Transactional
    public ResumeDto uploadResume(MultipartFile file) {
        Candidate candidate = candidateContextService.requireCurrentCandidate();
        ValidatedResumeFile validated = uploadValidator.validate(file);

        String objectKey =
                "resumes/"
                        + candidate.getId()
                        + "/"
                        + UUID.randomUUID()
                        + "-"
                        + validated.fileName();

        StoredObjectReference storedReference;
        try {
            storedReference =
                    objectStorageService.upload(
                            objectKey,
                            file.getInputStream(),
                            file.getSize(),
                            validated.contentType() != null
                                    ? validated.contentType()
                                    : "application/octet-stream");
        } catch (IOException ex) {
            throw new ObjectStorageException("Failed to read uploaded resume file", ex);
        }

        Resume resume = new Resume();
        resume.setCandidate(candidate);
        resume.setFileName(validated.fileName());
        resume.setFileUrl(storedReference.objectKey());
        resume.setFileType(validated.fileType());
        resume.setParsedStatus(ResumeParsedStatus.PENDING);
        resume.setUploadedAt(Instant.now());
        resume.setActive(true);

        Resume savedResume = resumeRepository.save(resume);

        try {
            publishParsingJob(savedResume);
        } catch (ResumeQueuePublishException ex) {
            log.warn(
                    "Rolling back resume upload {} after queue publish failure",
                    savedResume.getId(),
                    ex);
            objectStorageService.delete(storedReference.objectKey());
            resumeRepository.delete(savedResume);
            throw ex;
        }

        return toDto(savedResume);
    }

    @Transactional(readOnly = true)
    public List<ResumeDto> listCurrentCandidateResumes() {
        Candidate candidate = candidateContextService.requireCurrentCandidate();
        return resumeRepository.findByCandidateIdAndActiveTrue(candidate.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResumeDto getResume(Long resumeId) {
        AuthenticatedUser user = candidateContextService.requireAuthenticatedUser();
        Resume resume =
                resumeRepository
                        .findByIdAndActiveTrue(resumeId)
                        .orElseThrow(() -> new NotFoundException("Resume not found"));
        candidateContextService.verifyResumeOwnership(resume.getCandidate(), user);
        return toDto(resume);
    }

    @Transactional
    public void deactivateResume(Long resumeId) {
        AuthenticatedUser user = candidateContextService.requireAuthenticatedUser();
        Resume resume =
                resumeRepository
                        .findByIdAndActiveTrue(resumeId)
                        .orElseThrow(() -> new NotFoundException("Resume not found"));
        candidateContextService.verifyResumeOwnership(resume.getCandidate(), user);

        resume.setActive(false);
        resumeRepository.save(resume);
    }

    private void publishParsingJob(Resume resume) {
        if (!properties.getParsing().isEnabled()) {
            return;
        }

        ResumeParsingJobMessage message =
                new ResumeParsingJobMessage(
                        resume.getId(),
                        resume.getCandidate().getId(),
                        resume.getFileUrl(),
                        resume.getFileType().name());

        int maxAttempts = Math.max(1, properties.getParsing().getMaxPublishAttempts());
        RuntimeException lastFailure = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                parsingQueuePublisher.publish(message);
                return;
            } catch (RuntimeException ex) {
                lastFailure = ex;
                log.warn(
                        "Failed to publish resume parsing job for resume {} (attempt {}/{})",
                        resume.getId(),
                        attempt,
                        maxAttempts,
                        ex);
            }
        }

        throw new ResumeQueuePublishException(
                "Failed to enqueue resume for parsing after " + maxAttempts + " attempts",
                lastFailure);
    }

    private ResumeDto toDto(Resume resume) {
        return new ResumeDto(
                resume.getId(),
                resume.getCandidate().getId(),
                resume.getFileName(),
                resume.getFileUrl(),
                resume.getFileType(),
                resume.getParsedStatus(),
                resume.getUploadedAt(),
                resume.getExtractedText(),
                resume.getParsingErrorReason(),
                resume.isActive());
    }
}
