package com.hirelens.candidate.parsing;

import com.hirelens.candidate.entity.Resume;
import com.hirelens.candidate.entity.ResumeFileType;
import com.hirelens.candidate.entity.ResumeParsedStatus;
import com.hirelens.candidate.exception.ObjectStorageException;
import com.hirelens.candidate.parsing.exception.ResumeParsingException;
import com.hirelens.candidate.parsing.model.ParsedResumeText;
import com.hirelens.candidate.queue.ResumeParsingJobMessage;
import com.hirelens.candidate.repository.ResumeRepository;
import com.hirelens.candidate.storage.ObjectStorageService;
import com.hirelens.common.enrichment.ResumeEnrichmentTrigger;
import com.hirelens.common.exception.NotFoundException;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumeParsingPipelineService {

    private static final Logger log = LoggerFactory.getLogger(ResumeParsingPipelineService.class);

    private final ResumeRepository resumeRepository;
    private final ObjectStorageService objectStorageService;
    private final ResumeDocumentParser resumeDocumentParser;
    private final ResumeParsingMetrics parsingMetrics;
    private final ObjectProvider<Tracer> tracerProvider;
    private final ObjectProvider<ResumeEnrichmentTrigger> enrichmentTriggerProvider;

    public ResumeParsingPipelineService(
            ResumeRepository resumeRepository,
            ObjectStorageService objectStorageService,
            ResumeDocumentParser resumeDocumentParser,
            ResumeParsingMetrics parsingMetrics,
            ObjectProvider<Tracer> tracerProvider,
            ObjectProvider<ResumeEnrichmentTrigger> enrichmentTriggerProvider) {
        this.resumeRepository = resumeRepository;
        this.objectStorageService = objectStorageService;
        this.resumeDocumentParser = resumeDocumentParser;
        this.parsingMetrics = parsingMetrics;
        this.tracerProvider = tracerProvider;
        this.enrichmentTriggerProvider = enrichmentTriggerProvider;
    }

    @Transactional
    public void processParsingJob(ResumeParsingJobMessage message) {
        long startedAt = System.nanoTime();
        populateLoggingContext(message);

        try {
            log.info(
                    "Resume parsing started resumeId={} candidateId={} status={} traceId={}",
                    message.resumeId(),
                    message.candidateId(),
                    ResumeParsedStatus.PROCESSING,
                    currentTraceId());

            Resume resume =
                    resumeRepository
                            .findById(message.resumeId())
                            .orElseThrow(
                                    () ->
                                            new NotFoundException(
                                                    "Resume not found: " + message.resumeId()));

            if (!resume.isActive()) {
                throw new ResumeParsingException("Resume is inactive and cannot be parsed");
            }

            resume.setParsedStatus(ResumeParsedStatus.PROCESSING);
            resume.setParsingErrorReason(null);
            resumeRepository.saveAndFlush(resume);

            byte[] content = objectStorageService.download(message.objectKey());
            ResumeFileType fileType = resolveFileType(message.fileType(), resume.getFileType());
            ParsedResumeText parsed =
                    resumeDocumentParser.parse(content, fileType, resume.getFileName());

            resume.setExtractedText(parsed.text());
            resume.setParsedStatus(ResumeParsedStatus.PARSED);
            resume.setParsingErrorReason(null);
            resumeRepository.save(resume);

            parsingMetrics.recordSuccess(System.nanoTime() - startedAt);
            log.info(
                    "Resume parsing completed resumeId={} candidateId={} status={} ocrUsed={} traceId={}",
                    message.resumeId(),
                    message.candidateId(),
                    ResumeParsedStatus.PARSED,
                    parsed.ocrUsed(),
                    currentTraceId());

            triggerEnrichmentSafely(message);
        } catch (Exception ex) {
            parsingMetrics.recordFailure(System.nanoTime() - startedAt);
            markFailed(message, ex);
            log.warn(
                    "Resume parsing failed resumeId={} candidateId={} status={} reason={} traceId={}",
                    message.resumeId(),
                    message.candidateId(),
                    ResumeParsedStatus.FAILED,
                    ex.getMessage(),
                    currentTraceId(),
                    ex);
        } finally {
            clearLoggingContext();
        }
    }

    private void markFailed(ResumeParsingJobMessage message, Exception ex) {
        resumeRepository
                .findById(message.resumeId())
                .ifPresent(
                        resume -> {
                            resume.setParsedStatus(ResumeParsedStatus.FAILED);
                            resume.setParsingErrorReason(resolveErrorReason(ex));
                            resumeRepository.save(resume);
                        });
    }

    private String resolveErrorReason(Exception ex) {
        if (ex instanceof ResumeParsingException || ex instanceof ObjectStorageException) {
            return ex.getMessage();
        }
        if (ex instanceof NotFoundException) {
            return ex.getMessage();
        }
        return "Unexpected resume parsing failure";
    }

    private ResumeFileType resolveFileType(String fileType, ResumeFileType fallback) {
        if (fileType == null || fileType.isBlank()) {
            return fallback;
        }
        try {
            return ResumeFileType.valueOf(fileType);
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }

    private void populateLoggingContext(ResumeParsingJobMessage message) {
        MDC.put("resumeId", String.valueOf(message.resumeId()));
        MDC.put("candidateId", String.valueOf(message.candidateId()));
        MDC.put("traceId", currentTraceId());
    }

    private void clearLoggingContext() {
        MDC.remove("resumeId");
        MDC.remove("candidateId");
        MDC.remove("traceId");
    }

    private String currentTraceId() {
        Tracer tracer = tracerProvider.getIfAvailable();
        if (tracer != null && tracer.currentSpan() != null) {
            return tracer.currentSpan().context().traceId();
        }
        String traceId = MDC.get("traceId");
        return traceId != null ? traceId : "n/a";
    }

    private void triggerEnrichmentSafely(ResumeParsingJobMessage message) {
        enrichmentTriggerProvider.ifAvailable(
                trigger -> {
                    try {
                        trigger.onResumeParsed(message.resumeId(), message.candidateId());
                    } catch (Exception ex) {
                        log.warn(
                                "Failed to trigger enrichment for resume {}: {}",
                                message.resumeId(),
                                ex.getMessage(),
                                ex);
                    }
                });
    }
}
