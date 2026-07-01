package com.hirelens.ai.enrichment;

import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.ai.exception.EnrichmentProcessingException;
import com.hirelens.ai.exception.EnrichmentValidationException;
import com.hirelens.ai.queue.ResumeEnrichmentJobMessage;
import com.hirelens.ai.repository.ResumeEnrichmentRepository;
import com.hirelens.candidate.entity.Resume;
import com.hirelens.candidate.entity.ResumeParsedStatus;
import com.hirelens.candidate.repository.ResumeRepository;
import com.hirelens.common.embedding.CandidateEmbeddingTrigger;
import com.hirelens.common.exception.NotFoundException;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumeEnrichmentPipelineService {

    private static final Logger log =
            LoggerFactory.getLogger(ResumeEnrichmentPipelineService.class);

    private final ResumeRepository resumeRepository;
    private final ResumeEnrichmentRepository enrichmentRepository;
    private final AiEnrichmentClient aiEnrichmentClient;
    private final EnrichmentResultMapper resultMapper;
    private final ResumeEnrichmentMetrics enrichmentMetrics;
    private final ObjectProvider<Tracer> tracerProvider;
    private final ObjectProvider<CandidateEmbeddingTrigger> embeddingTriggerProvider;

    public ResumeEnrichmentPipelineService(
            ResumeRepository resumeRepository,
            ResumeEnrichmentRepository enrichmentRepository,
            AiEnrichmentClient aiEnrichmentClient,
            EnrichmentResultMapper resultMapper,
            ResumeEnrichmentMetrics enrichmentMetrics,
            ObjectProvider<Tracer> tracerProvider,
            ObjectProvider<CandidateEmbeddingTrigger> embeddingTriggerProvider) {
        this.resumeRepository = resumeRepository;
        this.enrichmentRepository = enrichmentRepository;
        this.aiEnrichmentClient = aiEnrichmentClient;
        this.resultMapper = resultMapper;
        this.enrichmentMetrics = enrichmentMetrics;
        this.tracerProvider = tracerProvider;
        this.embeddingTriggerProvider = embeddingTriggerProvider;
    }

    @Transactional
    public void processEnrichmentJob(ResumeEnrichmentJobMessage message) {
        long startedAt = System.nanoTime();
        populateLoggingContext(message);

        try {
            log.info(
                    "Resume enrichment started resumeId={} candidateId={} status={} traceId={}",
                    message.resumeId(),
                    message.candidateId(),
                    EnrichmentStatus.PROCESSING,
                    currentTraceId());

            Resume resume =
                    resumeRepository
                            .findById(message.resumeId())
                            .orElseThrow(
                                    () ->
                                            new NotFoundException(
                                                    "Resume not found: " + message.resumeId()));

            if (resume.getParsedStatus() != ResumeParsedStatus.PARSED) {
                throw new EnrichmentProcessingException(
                        "Resume must be parsed before enrichment can run");
            }
            if (resume.getExtractedText() == null || resume.getExtractedText().isBlank()) {
                throw new EnrichmentProcessingException("Parsed resume text is unavailable");
            }

            ResumeEnrichment enrichment =
                    enrichmentRepository
                            .findByResumeId(message.resumeId())
                            .orElseGet(ResumeEnrichment::new);
            enrichment.setResumeId(message.resumeId());
            enrichment.setCandidateId(message.candidateId());
            enrichment.setStatus(EnrichmentStatus.PROCESSING);
            enrichment.setErrorReason(null);
            enrichment = enrichmentRepository.saveAndFlush(enrichment);

            var extraction = aiEnrichmentClient.extractInsights(resume.getExtractedText());
            resultMapper.applyExtraction(enrichment, extraction);
            enrichmentRepository.save(enrichment);

            Long enrichmentId = enrichment.getId();
            embeddingTriggerProvider.ifAvailable(
                    trigger -> {
                        try {
                            trigger.onEnrichmentCompleted(
                                    message.candidateId(),
                                    message.resumeId(),
                                    enrichmentId);
                        } catch (Exception triggerEx) {
                            log.warn(
                                    "Failed to trigger candidate embedding after enrichment resumeId={} candidateId={}: {}",
                                    message.resumeId(),
                                    message.candidateId(),
                                    triggerEx.getMessage(),
                                    triggerEx);
                        }
                    });

            enrichmentMetrics.recordSuccess(System.nanoTime() - startedAt);
            log.info(
                    "Resume enrichment completed resumeId={} candidateId={} status={} traceId={}",
                    message.resumeId(),
                    message.candidateId(),
                    EnrichmentStatus.COMPLETED,
                    currentTraceId());
        } catch (Exception ex) {
            enrichmentMetrics.recordFailure(System.nanoTime() - startedAt);
            markFailed(message, ex);
            log.warn(
                    "Resume enrichment failed resumeId={} candidateId={} status={} reason={} traceId={}",
                    message.resumeId(),
                    message.candidateId(),
                    EnrichmentStatus.FAILED,
                    ex.getMessage(),
                    currentTraceId(),
                    ex);
        } finally {
            clearLoggingContext();
        }
    }

    @Transactional
    public ResumeEnrichment queueEnrichmentJob(Long resumeId, Long candidateId) {
        ResumeEnrichment enrichment =
                enrichmentRepository.findByResumeId(resumeId).orElseGet(ResumeEnrichment::new);
        enrichment.setResumeId(resumeId);
        enrichment.setCandidateId(candidateId);
        enrichment.setStatus(EnrichmentStatus.QUEUED);
        enrichment.setErrorReason(null);
        return enrichmentRepository.save(enrichment);
    }

    private void markFailed(ResumeEnrichmentJobMessage message, Exception ex) {
        enrichmentRepository
                .findByResumeId(message.resumeId())
                .ifPresent(
                        enrichment -> {
                            enrichment.setStatus(EnrichmentStatus.FAILED);
                            enrichment.setErrorReason(resolveErrorReason(ex));
                            enrichmentRepository.save(enrichment);
                        });
    }

    private String resolveErrorReason(Exception ex) {
        if (ex instanceof EnrichmentProcessingException
                || ex instanceof EnrichmentValidationException) {
            return ex.getMessage();
        }
        if (ex instanceof NotFoundException) {
            return ex.getMessage();
        }
        return "Unexpected resume enrichment failure";
    }

    private void populateLoggingContext(ResumeEnrichmentJobMessage message) {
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
}
