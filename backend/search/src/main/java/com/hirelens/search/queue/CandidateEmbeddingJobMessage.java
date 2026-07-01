package com.hirelens.search.queue;

public record CandidateEmbeddingJobMessage(
        Long candidateId, Long resumeId, Long enrichmentId, int attempt) {

    public CandidateEmbeddingJobMessage(Long candidateId, Long resumeId, Long enrichmentId) {
        this(candidateId, resumeId, enrichmentId, 1);
    }
}
