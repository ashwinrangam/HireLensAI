package com.hirelens.jobs.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.ai.repository.ResumeEnrichmentRepository;
import com.hirelens.ai.summary.ApplicationAiSummaryMetrics;
import com.hirelens.ai.summary.CandidateJobSummaryClient;
import com.hirelens.ai.summary.CandidateJobSummaryInput;
import com.hirelens.ai.summary.CandidateJobSummaryResponse;
import com.hirelens.ai.summary.SourceHashComputer;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.Resume;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.candidate.repository.ResumeRepository;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.AiSummaryResponse;
import com.hirelens.jobs.dto.GapItem;
import com.hirelens.jobs.dto.ScoreBreakdown;
import com.hirelens.jobs.dto.StrengthItem;
import com.hirelens.jobs.entity.AiSummaryStatus;
import com.hirelens.jobs.entity.ApplicationAiSummary;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.repository.ApplicationAiSummaryRepository;
import com.hirelens.jobs.repository.JobApplicationRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationAiSummaryService {

    private static final Logger log = LoggerFactory.getLogger(ApplicationAiSummaryService.class);

    private final EmployerContextService employerContextService;
    private final JobApplicationRepository jobApplicationRepository;
    private final ApplicationAiSummaryRepository summaryRepository;
    private final CandidateRepository candidateRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeEnrichmentRepository enrichmentRepository;
    private final CandidateJobSummaryClient summaryClient;
    private final SourceHashComputer sourceHashComputer;
    private final ApplicationAiSummaryMetrics metrics;
    private final ObjectMapper objectMapper;

    public ApplicationAiSummaryService(
            EmployerContextService employerContextService,
            JobApplicationRepository jobApplicationRepository,
            ApplicationAiSummaryRepository summaryRepository,
            CandidateRepository candidateRepository,
            ResumeRepository resumeRepository,
            ResumeEnrichmentRepository enrichmentRepository,
            CandidateJobSummaryClient summaryClient,
            SourceHashComputer sourceHashComputer,
            ApplicationAiSummaryMetrics metrics,
            ObjectMapper objectMapper) {
        this.employerContextService = employerContextService;
        this.jobApplicationRepository = jobApplicationRepository;
        this.summaryRepository = summaryRepository;
        this.candidateRepository = candidateRepository;
        this.resumeRepository = resumeRepository;
        this.enrichmentRepository = enrichmentRepository;
        this.summaryClient = summaryClient;
        this.sourceHashComputer = sourceHashComputer;
        this.metrics = metrics;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AiSummaryResponse generate(Long applicationId) {
        return generateInternal(applicationId, false);
    }

    @Transactional
    public AiSummaryResponse regenerate(Long applicationId) {
        return generateInternal(applicationId, true);
    }

    @Transactional(readOnly = true)
    public AiSummaryResponse get(Long applicationId) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        JobApplication application = requireEmployerApplication(applicationId, employer);

        ApplicationAiSummary summary =
                summaryRepository
                        .findTopByApplicationIdOrderByVersionDesc(applicationId)
                        .orElseThrow(() -> new NotFoundException("AI summary not found"));

        CandidateJobSummaryInput currentInput = buildInput(application);
        String currentHash = sourceHashComputer.compute(currentInput);
        boolean stale = !currentHash.equals(summary.getSourceHash());

        return toResponse(summary, stale);
    }

    private AiSummaryResponse generateInternal(Long applicationId, boolean forceRegenerate) {
        long startedAt = System.nanoTime();
        Employer employer = employerContextService.requireActiveEmployerProfile();
        JobApplication application = requireEmployerApplication(applicationId, employer);

        if (application.getCandidate() == null) {
            throw new BusinessException("Application has no linked candidate");
        }

        CandidateJobSummaryInput input = buildInput(application);
        String sourceHash = sourceHashComputer.compute(input);

        if (!forceRegenerate) {
            ApplicationAiSummary existing =
                    summaryRepository
                            .findTopByApplicationIdAndStatusOrderByVersionDesc(
                                    applicationId, AiSummaryStatus.COMPLETED)
                            .orElse(null);
            if (existing != null && sourceHash.equals(existing.getSourceHash())) {
                log.info(
                        "Returning cached AI summary applicationId={} version={}",
                        applicationId,
                        existing.getVersion());
                return toResponse(existing, false);
            }
        }

        int nextVersion = summaryRepository.findMaxVersionByApplicationId(applicationId) + 1;
        ApplicationAiSummary summary = new ApplicationAiSummary();
        summary.setApplicationId(applicationId);
        summary.setCandidateId(application.getCandidate().getId());
        summary.setJobId(application.getJob().getId());
        summary.setEmployerId(employer.getId());
        summary.setVersion(nextVersion);
        summary.setStatus(AiSummaryStatus.GENERATING);
        summary.setSourceHash(sourceHash);
        summary.setDisclaimer(AiSummaryConstants.DECISION_SUPPORT_DISCLAIMER);
        summary = summaryRepository.save(summary);

        try {
            CandidateJobSummaryResponse generated = summaryClient.generateSummary(input);
            summary.setFitScore(generated.fitScore());
            summary.setSkillsScore(generated.skillsScore());
            summary.setExperienceScore(generated.experienceScore());
            summary.setSeniorityScore(generated.seniorityScore());
            summary.setDomainScore(generated.domainScore());
            summary.setLocationScore(generated.locationScore());
            summary.setStrengthsJson(writeJson(mapStrengths(generated)));
            summary.setGapsJson(writeJson(mapGaps(generated)));
            summary.setStatus(AiSummaryStatus.COMPLETED);
            summary.setGeneratedAt(Instant.now());
            summaryRepository.save(summary);

            metrics.recordSuccess(System.nanoTime() - startedAt);
            log.info(
                    "Generated AI summary applicationId={} version={} fitScore={}",
                    applicationId,
                    summary.getVersion(),
                    summary.getFitScore());

            return toResponse(summary, false);
        } catch (RuntimeException ex) {
            summary.setStatus(AiSummaryStatus.FAILED);
            summaryRepository.save(summary);
            metrics.recordFailure(System.nanoTime() - startedAt);
            log.error("AI summary generation failed applicationId={}", applicationId, ex);
            throw ex;
        }
    }

    private CandidateJobSummaryInput buildInput(JobApplication application) {
        Long candidateId = application.getCandidate().getId();
        Candidate candidate =
                candidateRepository
                        .findById(candidateId)
                        .orElseThrow(() -> new NotFoundException("Candidate not found"));

        Resume resume =
                resumeRepository.findByCandidateIdAndActiveTrue(candidateId).stream()
                        .findFirst()
                        .orElse(null);

        ResumeEnrichment enrichment =
                resume != null
                        ? enrichmentRepository
                                .findByResumeIdAndStatus(resume.getId(), EnrichmentStatus.COMPLETED)
                                .orElse(null)
                        : enrichmentRepository.findByCandidateId(candidateId).stream()
                                .filter(item -> item.getStatus() == EnrichmentStatus.COMPLETED)
                                .findFirst()
                                .orElse(null);

        Job job = application.getJob();
        List<String> enrichmentSkills = new ArrayList<>();
        List<String> enrichmentDomains = new ArrayList<>();
        List<String> enrichmentTitles = new ArrayList<>();
        Long enrichmentId = null;
        String enrichmentSeniority = null;

        if (enrichment != null) {
            enrichmentId = enrichment.getId();
            enrichmentSeniority =
                    enrichment.getSeniority() == null ? null : enrichment.getSeniority().name();
            enrichment.getSkills().forEach(skill -> enrichmentSkills.add(skill.getName()));
            enrichment.getDomains().forEach(domain -> enrichmentDomains.add(domain.getDomain()));
            enrichment.getExperiences().forEach(exp -> {
                if (exp.getTitle() != null) {
                    enrichmentTitles.add(exp.getTitle());
                }
            });
            enrichment.getTitles().forEach(title -> enrichmentTitles.add(title.getTitle()));
        }

        return new CandidateJobSummaryInput(
                candidateId,
                candidate.getFirstName(),
                candidate.getLastName(),
                candidate.getHeadline(),
                candidate.getLocation(),
                candidate.getExperienceSummary(),
                candidate.getSkills(),
                resume != null ? resume.getExtractedText() : null,
                enrichmentId,
                enrichmentSkills,
                enrichmentDomains,
                enrichmentSeniority,
                enrichmentTitles,
                job.getTitle(),
                job.getDescription(),
                job.getLocation(),
                job.getSkills());
    }

    JobApplication requireEmployerApplication(Long applicationId, Employer employer) {
        JobApplication application =
                jobApplicationRepository
                        .findByIdWithJobAndCompany(applicationId)
                        .orElseThrow(() -> new NotFoundException("Application not found"));

        Job job = application.getJob();
        if (application.getEmployerId() != null && !application.getEmployerId().equals(employer.getId())) {
            throw new NotFoundException("Application not found");
        }
        if (job.getEmployerId() != null) {
            if (!job.getEmployerId().equals(employer.getId())) {
                throw new NotFoundException("Application not found");
            }
        } else if (!job.getCompany().getId().equals(employer.getCompany().getId())) {
            throw new NotFoundException("Application not found");
        }

        return application;
    }

    private AiSummaryResponse toResponse(ApplicationAiSummary summary, boolean stale) {
        return new AiSummaryResponse(
                summary.getApplicationId(),
                summary.getCandidateId(),
                summary.getJobId(),
                summary.getVersion(),
                summary.getStatus(),
                summary.getFitScore() == null ? 0 : summary.getFitScore(),
                new ScoreBreakdown(
                        summary.getSkillsScore(),
                        summary.getExperienceScore(),
                        summary.getSeniorityScore(),
                        summary.getDomainScore(),
                        summary.getLocationScore()),
                readStrengths(summary.getStrengthsJson()),
                readGaps(summary.getGapsJson()),
                stale,
                AiSummaryConstants.DECISION_SUPPORT_DISCLAIMER,
                summary.getGeneratedAt());
    }

    private List<StrengthItem> mapStrengths(CandidateJobSummaryResponse generated) {
        return generated.strengths().stream()
                .map(item -> new StrengthItem(item.category(), item.title(), item.explanation()))
                .toList();
    }

    private List<GapItem> mapGaps(CandidateJobSummaryResponse generated) {
        return generated.gaps().stream()
                .map(item -> new GapItem(item.category(), item.title(), item.explanation()))
                .toList();
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize summary JSON", ex);
        }
    }

    private List<StrengthItem> readStrengths(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<StrengthItem>>() {});
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to deserialize strengths JSON", ex);
        }
    }

    private List<GapItem> readGaps(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<GapItem>>() {});
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to deserialize gaps JSON", ex);
        }
    }
}
