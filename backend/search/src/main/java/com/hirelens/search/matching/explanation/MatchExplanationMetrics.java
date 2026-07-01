package com.hirelens.search.matching.explanation;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class MatchExplanationMetrics {

    private static final String METRIC_PREFIX = "matching.explanation";

    private final Counter requestCounter;
    private final Counter cacheHitCounter;
    private final Timer requestTimer;

    public MatchExplanationMetrics(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable();
        if (meterRegistry == null) {
            requestCounter = null;
            cacheHitCounter = null;
            requestTimer = null;
            return;
        }
        requestCounter =
                Counter.builder(METRIC_PREFIX + ".total")
                        .description("Match explanation requests")
                        .register(meterRegistry);
        cacheHitCounter =
                Counter.builder(METRIC_PREFIX + ".cache_hit")
                        .description("Match explanation cache hits")
                        .register(meterRegistry);
        requestTimer =
                Timer.builder(METRIC_PREFIX + ".duration")
                        .description("Match explanation request duration")
                        .publishPercentiles(0.5, 0.95)
                        .register(meterRegistry);
    }

    public void recordRequest(long durationNanos, boolean cacheHit) {
        if (requestCounter == null) {
            return;
        }
        requestCounter.increment();
        if (cacheHit) {
            cacheHitCounter.increment();
        }
        requestTimer.record(java.time.Duration.ofNanos(durationNanos));
    }
}
