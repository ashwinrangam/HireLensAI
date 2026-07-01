package com.hirelens.ai.summary;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class ApplicationAiSummaryMetrics {

    private static final String METRIC_NAME = "application.ai.summary";

    private final Counter successCounter;
    private final Counter failureCounter;
    private final Timer processingTimer;

    public ApplicationAiSummaryMetrics(ObjectProvider<MeterRegistry> meterRegistryProvider) {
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
                        .description("Successful application AI summary generations")
                        .register(meterRegistry);
        failureCounter =
                Counter.builder(METRIC_NAME + ".total")
                        .tag("result", "failure")
                        .description("Failed application AI summary generations")
                        .register(meterRegistry);
        processingTimer =
                Timer.builder(METRIC_NAME + ".duration")
                        .description("Application AI summary generation duration")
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
