package com.hirelens.search.matching.engine;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class MatchingEngineMetrics {

    private static final String METRIC_PREFIX = "matching.engine";

    private final MeterRegistry meterRegistry;

    public MatchingEngineMetrics(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        this.meterRegistry = meterRegistryProvider.getIfAvailable();
    }

    public void recordRequest(String operation, long durationNanos) {
        if (meterRegistry == null) {
            return;
        }
        Counter.builder(METRIC_PREFIX + ".total")
                .description("Matching engine requests")
                .tag("operation", operation)
                .register(meterRegistry)
                .increment();
        Timer.builder(METRIC_PREFIX + ".duration")
                .description("Matching engine request duration")
                .tag("operation", operation)
                .publishPercentiles(0.5, 0.95)
                .register(meterRegistry)
                .record(java.time.Duration.ofNanos(durationNanos));
    }
}
