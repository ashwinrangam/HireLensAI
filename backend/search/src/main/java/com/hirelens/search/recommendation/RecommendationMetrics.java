package com.hirelens.search.recommendation;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class RecommendationMetrics {

    private final Counter jobRecommendationsCounter;
    private final Counter candidateRecommendationsCounter;

    public RecommendationMetrics(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable();
        if (meterRegistry == null) {
            jobRecommendationsCounter = null;
            candidateRecommendationsCounter = null;
            return;
        }
        jobRecommendationsCounter =
                Counter.builder("recommendations.jobs.total")
                        .description("Job recommendation requests served")
                        .register(meterRegistry);
        candidateRecommendationsCounter =
                Counter.builder("recommendations.candidates.total")
                        .description("Candidate recommendation requests served")
                        .register(meterRegistry);
    }

    public void recordJobRecommendations() {
        if (jobRecommendationsCounter != null) {
            jobRecommendationsCounter.increment();
        }
    }

    public void recordCandidateRecommendations() {
        if (candidateRecommendationsCounter != null) {
            candidateRecommendationsCounter.increment();
        }
    }
}
