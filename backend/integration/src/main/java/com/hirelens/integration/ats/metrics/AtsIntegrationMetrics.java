package com.hirelens.integration.ats.metrics;

import com.hirelens.integration.ats.AtsProvider;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class AtsIntegrationMetrics {

    private final Counter connectionCounter;
    private final Counter syncCounter;

    public AtsIntegrationMetrics(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable();
        if (meterRegistry == null) {
            connectionCounter = null;
            syncCounter = null;
            return;
        }
        connectionCounter =
                Counter.builder("ats.connection.total")
                        .description("ATS connection lifecycle events")
                        .register(meterRegistry);
        syncCounter =
                Counter.builder("ats.sync.total")
                        .description("ATS sync job outcomes")
                        .register(meterRegistry);
    }

    public void recordConnection(String action, AtsProvider provider) {
        if (connectionCounter == null) {
            return;
        }
        connectionCounter.increment();
    }

    public void recordSync(String result, AtsProvider provider) {
        if (syncCounter == null) {
            return;
        }
        syncCounter.increment();
    }
}
