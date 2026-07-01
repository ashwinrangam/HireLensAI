package com.hirelens.search.matching;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class CandidateJobMatchMetrics {

    private static final String METRIC_NAME = "candidate.job.match";

    private final Counter requestCounter;
    private final Timer requestTimer;

    public CandidateJobMatchMetrics(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable();
        if (meterRegistry == null) {
            requestCounter = null;
            requestTimer = null;
            return;
        }
        requestCounter =
                Counter.builder(METRIC_NAME + ".total")
                        .description("Candidate-to-job vector match requests")
                        .register(meterRegistry);
        requestTimer =
                Timer.builder(METRIC_NAME + ".duration")
                        .description("Candidate-to-job vector match duration")
                        .publishPercentiles(0.5, 0.95)
                        .register(meterRegistry);
    }

    public void recordRequest(long durationNanos) {
        if (requestCounter == null) {
            return;
        }
        requestCounter.increment();
        requestTimer.record(java.time.Duration.ofNanos(durationNanos));
    }
}
