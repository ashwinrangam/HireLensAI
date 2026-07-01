package com.hirelens.search.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hirelens.search.embedding")
public class SearchEmbeddingProperties {

    private boolean enabled = true;
    private boolean workerEnabled = false;
    private boolean syncDispatch = true;
    private String queueName = "candidate-embedding-queue";
    private long pollIntervalMs = 2000;
    private int maxRetries = 2;
    private String modelName = "hirelens-hash-embedding-v1";
    private String vectorVersion = "1";
    private int dimensions = 384;
    private String candidatesIndex = "hirelens-candidates";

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

    public long getPollIntervalMs() {
        return pollIntervalMs;
    }

    public void setPollIntervalMs(long pollIntervalMs) {
        this.pollIntervalMs = pollIntervalMs;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getVectorVersion() {
        return vectorVersion;
    }

    public void setVectorVersion(String vectorVersion) {
        this.vectorVersion = vectorVersion;
    }

    public int getDimensions() {
        return dimensions;
    }

    public void setDimensions(int dimensions) {
        this.dimensions = dimensions;
    }

    public String getCandidatesIndex() {
        return candidatesIndex;
    }

    public void setCandidatesIndex(String candidatesIndex) {
        this.candidatesIndex = candidatesIndex;
    }
}
