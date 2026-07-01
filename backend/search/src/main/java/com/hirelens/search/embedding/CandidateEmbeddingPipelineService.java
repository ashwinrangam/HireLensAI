package com.hirelens.search.embedding;

import com.hirelens.common.exception.NotFoundException;
import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.embedding.model.CandidateProfileText;
import com.hirelens.search.embedding.model.EmbeddingResult;
import com.hirelens.search.entity.CandidateEmbedding;
import com.hirelens.search.entity.EmbeddingIndexStatus;
import com.hirelens.search.exception.EmbeddingProcessingException;
import com.hirelens.search.index.CandidateSearchIndexer;
import com.hirelens.search.queue.CandidateEmbeddingJobMessage;
import com.hirelens.search.repository.CandidateEmbeddingRepository;
import com.hirelens.search.util.EmbeddingVectorUtil;
import io.micrometer.tracing.Tracer;
import java.time.Instant;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateEmbeddingPipelineService {

    private static final Logger log =
            LoggerFactory.getLogger(CandidateEmbeddingPipelineService.class);

    private final SearchEmbeddingProperties properties;
    private final CandidateProfileTextBuilder profileTextBuilder;
    private final EmbeddingProvider embeddingProvider;
    private final CandidateEmbeddingRepository embeddingRepository;
    private final CandidateSearchIndexer searchIndexer;
    private final CandidateEmbeddingMetrics embeddingMetrics;
    private final ObjectProvider<Tracer> tracerProvider;

    public CandidateEmbeddingPipelineService(
            SearchEmbeddingProperties properties,
            CandidateProfileTextBuilder profileTextBuilder,
            EmbeddingProvider embeddingProvider,
            CandidateEmbeddingRepository embeddingRepository,
            CandidateSearchIndexer searchIndexer,
            CandidateEmbeddingMetrics embeddingMetrics,
            ObjectProvider<Tracer> tracerProvider) {
        this.properties = properties;
        this.profileTextBuilder = profileTextBuilder;
        this.embeddingProvider = embeddingProvider;
        this.embeddingRepository = embeddingRepository;
        this.searchIndexer = searchIndexer;
        this.embeddingMetrics = embeddingMetrics;
        this.tracerProvider = tracerProvider;
    }

    @Transactional
    public void processEmbeddingJob(CandidateEmbeddingJobMessage message) {
        long startedAt = System.nanoTime();
        populateLoggingContext(message);

        try {
            log.info(
                    "Candidate embedding started candidateId={} resumeId={} traceId={}",
                    message.candidateId(),
                    message.resumeId(),
                    currentTraceId());

            CandidateProfileText profileText =
                    profileTextBuilder.build(message.candidateId(), message.resumeId());

            CandidateEmbedding existing =
                    embeddingRepository.findByCandidateId(message.candidateId()).orElse(null);
            if (existing != null
                    && Objects.equals(existing.getSourceHash(), profileText.sourceHash())
                    && existing.getIndexStatus() != EmbeddingIndexStatus.FAILED) {
                existing.setResumeId(message.resumeId());
                existing.setEnrichmentId(profileText.enrichmentId());
                existing.setIndexStatus(EmbeddingIndexStatus.SKIPPED);
                existing.setIndexErrorReason(null);
                embeddingRepository.save(existing);
                embeddingMetrics.recordSkipped(System.nanoTime() - startedAt);
                log.info(
                        "Candidate embedding skipped candidateId={} sourceHash={} traceId={}",
                        message.candidateId(),
                        profileText.sourceHash(),
                        currentTraceId());
                return;
            }

            EmbeddingResult embeddingResult = embeddingProvider.generateEmbedding(profileText.fullText());
            CandidateEmbedding embedding =
                    existing != null ? existing : new CandidateEmbedding();
            embedding.setCandidateId(message.candidateId());
            embedding.setResumeId(message.resumeId());
            embedding.setEnrichmentId(profileText.enrichmentId());
            embedding.setModelName(embeddingResult.modelName());
            embedding.setVectorVersion(embeddingResult.vectorVersion());
            embedding.setSourceHash(profileText.sourceHash());
            embedding.setDimensions(embeddingResult.dimensions());
            embedding.setEmbeddingVector(EmbeddingVectorUtil.serialize(embeddingResult.vector()));
            embedding.setGeneratedAt(Instant.now());
            embedding.setIndexStatus(EmbeddingIndexStatus.PENDING);
            embedding.setIndexErrorReason(null);
            embeddingRepository.saveAndFlush(embedding);

            try {
                searchIndexer.indexCandidate(profileText, embeddingResult);
                embedding.setIndexStatus(EmbeddingIndexStatus.INDEXED);
                embedding.setIndexErrorReason(null);
            } catch (Exception indexEx) {
                embedding.setIndexStatus(EmbeddingIndexStatus.FAILED);
                embedding.setIndexErrorReason(resolveErrorReason(indexEx));
                log.warn(
                        "Candidate search indexing failed candidateId={} reason={} traceId={}",
                        message.candidateId(),
                        indexEx.getMessage(),
                        currentTraceId(),
                        indexEx);
            }
            embeddingRepository.save(embedding);

            embeddingMetrics.recordSuccess(System.nanoTime() - startedAt);
            log.info(
                    "Candidate embedding completed candidateId={} resumeId={} indexStatus={} traceId={}",
                    message.candidateId(),
                    message.resumeId(),
                    embedding.getIndexStatus(),
                    currentTraceId());
        } catch (Exception ex) {
            embeddingMetrics.recordFailure(System.nanoTime() - startedAt);
            markFailed(message, ex);
            log.warn(
                    "Candidate embedding failed candidateId={} resumeId={} attempt={} reason={} traceId={}",
                    message.candidateId(),
                    message.resumeId(),
                    message.attempt(),
                    ex.getMessage(),
                    currentTraceId(),
                    ex);
            scheduleRetryPlaceholder(message, ex);
        } finally {
            clearLoggingContext();
        }
    }

    private void markFailed(CandidateEmbeddingJobMessage message, Exception ex) {
        embeddingRepository
                .findByCandidateId(message.candidateId())
                .ifPresent(
                        embedding -> {
                            embedding.setIndexStatus(EmbeddingIndexStatus.FAILED);
                            embedding.setIndexErrorReason(resolveErrorReason(ex));
                            embeddingRepository.save(embedding);
                        });
    }

    private void scheduleRetryPlaceholder(CandidateEmbeddingJobMessage message, Exception ex) {
        if (message.attempt() >= properties.getMaxRetries()) {
            log.warn(
                    "Candidate embedding retry limit reached candidateId={} attempts={}",
                    message.candidateId(),
                    message.attempt());
            return;
        }
        log.info(
                "Candidate embedding retry placeholder candidateId={} nextAttempt={} reason={}",
                message.candidateId(),
                message.attempt() + 1,
                ex.getMessage());
    }

    private String resolveErrorReason(Exception ex) {
        if (ex instanceof EmbeddingProcessingException || ex instanceof NotFoundException) {
            return ex.getMessage();
        }
        return "Unexpected candidate embedding failure";
    }

    private void populateLoggingContext(CandidateEmbeddingJobMessage message) {
        MDC.put("candidateId", String.valueOf(message.candidateId()));
        MDC.put("resumeId", String.valueOf(message.resumeId()));
        MDC.put("traceId", currentTraceId());
    }

    private void clearLoggingContext() {
        MDC.remove("candidateId");
        MDC.remove("resumeId");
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
