package com.hirelens.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hirelens.ai.enrichment")
public class AiEnrichmentProperties {

    private boolean enabled = true;
    private boolean workerEnabled = false;
    private boolean syncDispatch = true;
    private String queueName = "resume-enrichment-queue";
    private int maxRetries = 2;
    private long pollIntervalMs = 2000;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isWorkerEnabled() {
        return workerEnabled;
    }

    public void setWorkerEnabled(boolean workerEnabled) {
        this.workerEnabled = workerEnabled;
    }

    public boolean isSyncDispatch() {
        return syncDispatch;
    }

    public void setSyncDispatch(boolean syncDispatch) {
        this.syncDispatch = syncDispatch;
    }

    public String getQueueName() {
        return queueName;
    }

    public void setQueueName(String queueName) {
        this.queueName = queueName;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public long getPollIntervalMs() {
        return pollIntervalMs;
    }

    public void setPollIntervalMs(long pollIntervalMs) {
        this.pollIntervalMs = pollIntervalMs;
    }
}
