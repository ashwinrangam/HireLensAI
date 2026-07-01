package com.hirelens.common.embedding;

/** Fired after AI enrichment completes successfully; failures must not affect enrichment. */
public interface CandidateEmbeddingTrigger {

    void onEnrichmentCompleted(Long candidateId, Long resumeId, Long enrichmentId);
}
