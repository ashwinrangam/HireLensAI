package com.hirelens.search.embedding;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class CandidateEmbeddingMetrics {

    private static final String METRIC_NAME = "candidate.embedding";

    private final Counter successCounter;
    private final Counter skippedCounter;
    private final Counter failureCounter;
    private final Timer processingTimer;

    public CandidateEmbeddingMetrics(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable();
        if (meterRegistry == null) {
            successCounter = null;
            skippedCounter = null;
            failureCounter = null;
            processingTimer = null;
            return;
        }
        successCounter =
                Counter.builder(METRIC_NAME + ".total")
                        .tag("result", "success")
                        .description("Successful candidate embedding jobs")
                        .register(meterRegistry);
        skippedCounter =
                Counter.builder(METRIC_NAME + ".total")
                        .tag("result", "skipped")
                        .description("Skipped candidate embedding jobs due to unchanged source")
                        .register(meterRegistry);
        failureCounter =
                Counter.builder(METRIC_NAME + ".total")
                        .tag("result", "failure")
                        .description("Failed candidate embedding jobs")
                        .register(meterRegistry);
        processingTimer =
                Timer.builder(METRIC_NAME + ".duration")
                        .description("Candidate embedding processing duration")
                        .publishPercentiles(0.5, 0.95)
                        .register(meterRegistry);
    }

    public void recordSuccess(long durationNanos) {
        if (successCounter == null) {
            return;
        }
        successCounter.increment();
        processingTimer.record(java.time.Duration.ofNanos(durationNanos));
    }

    public void recordSkipped(long durationNanos) {
        if (skippedCounter == null) {
            return;
        }
        skippedCounter.increment();
        processingTimer.record(java.time.Duration.ofNanos(durationNanos));
    }

    public void recordFailure(long durationNanos) {
        if (failureCounter == null) {
            return;
        }
        failureCounter.increment();
        processingTimer.record(java.time.Duration.ofNanos(durationNanos));
    }
}
