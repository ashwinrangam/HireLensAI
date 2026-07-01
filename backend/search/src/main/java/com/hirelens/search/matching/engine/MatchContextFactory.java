package com.hirelens.search.matching.engine;

import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.ai.repository.ResumeEnrichmentRepository;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.repository.CandidateRepository;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.search.entity.CandidateEmbedding;
import com.hirelens.search.entity.JobEmbedding;
import com.hirelens.search.repository.CandidateEmbeddingRepository;
import com.hirelens.search.repository.JobEmbeddingRepository;
import com.hirelens.search.util.EmbeddingVectorUtil;
import java.util.Comparator;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class MatchContextFactory {

    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;
    private final ResumeEnrichmentRepository enrichmentRepository;
    private final CandidateEmbeddingRepository candidateEmbeddingRepository;
    private final JobEmbeddingRepository jobEmbeddingRepository;

    public MatchContextFactory(
            CandidateRepository candidateRepository,
            JobRepository jobRepository,
            ResumeEnrichmentRepository enrichmentRepository,
            CandidateEmbeddingRepository candidateEmbeddingRepository,
            JobEmbeddingRepository jobEmbeddingRepository) {
        this.candidateRepository = candidateRepository;
        this.jobRepository = jobRepository;
        this.enrichmentRepository = enrichmentRepository;
        this.candidateEmbeddingRepository = candidateEmbeddingRepository;
        this.jobEmbeddingRepository = jobEmbeddingRepository;
    }

    public MatchContext build(Long candidateId, Long jobId) {
        Candidate candidate =
                candidateRepository
                        .findById(candidateId)
                        .orElseThrow(() -> new NotFoundException("Candidate not found"));
        Job job =
                jobRepository
                        .findById(jobId)
                        .orElseThrow(() -> new NotFoundException("Job not found"));

        Optional<ResumeEnrichment> enrichment = resolveEnrichment(candidateId);
        Optional<float[]> candidateEmbedding = loadCandidateEmbedding(candidateId);
        Optional<float[]> jobEmbedding = loadJobEmbedding(jobId);

        return new MatchContext(
                candidate,
                enrichment,
                candidateEmbedding,
                job,
                jobEmbedding,
                Optional.empty());
    }

    private Optional<ResumeEnrichment> resolveEnrichment(Long candidateId) {
        return enrichmentRepository.findByCandidateId(candidateId).stream()
                .filter(item -> item.getStatus() == EnrichmentStatus.COMPLETED)
                .max(Comparator.comparing(ResumeEnrichment::getId));
    }

    private Optional<float[]> loadCandidateEmbedding(Long candidateId) {
        Optional<CandidateEmbedding> embedding =
                candidateEmbeddingRepository.findByCandidateId(candidateId);
        if (embedding.isEmpty() || embedding.get().getEmbeddingVector().isBlank()) {
            return Optional.empty();
        }
        return Optional.of(EmbeddingVectorUtil.deserialize(embedding.get().getEmbeddingVector()));
    }

    private Optional<float[]> loadJobEmbedding(Long jobId) {
        Optional<JobEmbedding> embedding = jobEmbeddingRepository.findByJobId(jobId);
        if (embedding.isEmpty() || embedding.get().getEmbeddingVector().isBlank()) {
            return Optional.empty();
        }
        return Optional.of(EmbeddingVectorUtil.deserialize(embedding.get().getEmbeddingVector()));
    }
}
