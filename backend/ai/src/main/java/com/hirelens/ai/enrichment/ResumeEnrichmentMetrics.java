package com.hirelens.ai.enrichment;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class ResumeEnrichmentMetrics {

    private static final String METRIC_NAME = "resume.enrichment";

    private final Counter successCounter;
    private final Counter failureCounter;
    private final Timer processingTimer;

    public ResumeEnrichmentMetrics(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable();
        if (meterRegistry == null) {
            successCounter = null;
            failureCounter = null;
            processingTimer = null;
            return;
        }
        successCounter =
                Counter.builder(METRIC_NAME + ".total")
                        .tag("result", "success")
                        .description("Successful resume enrichment jobs")
                        .register(meterRegistry);
        failureCounter =
                Counter.builder(METRIC_NAME + ".total")
                        .tag("result", "failure")
                        .description("Failed resume enrichment jobs")
                        .register(meterRegistry);
        processingTimer =
                Timer.builder(METRIC_NAME + ".duration")
                        .description("Resume enrichment processing duration")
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

    public void recordFailure(long durationNanos) {
        if (failureCounter == null) {
            return;
        }
        failureCounter.increment();
        processingTimer.record(java.time.Duration.ofNanos(durationNanos));
    }
}
