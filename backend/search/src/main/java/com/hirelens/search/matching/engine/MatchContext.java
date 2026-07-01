package com.hirelens.search.matching.engine;

import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import java.math.BigDecimal;
import java.util.Optional;

public record MatchContext(
        Candidate candidate,
        Optional<ResumeEnrichment> enrichment,
        Optional<float[]> candidateEmbedding,
        Job job,
        Optional<float[]> jobEmbedding,
        Optional<BigDecimal> salaryExpectation) {

    public boolean hasVectorEmbeddings() {
        return candidateEmbedding.isPresent() && jobEmbedding.isPresent();
    }
}
