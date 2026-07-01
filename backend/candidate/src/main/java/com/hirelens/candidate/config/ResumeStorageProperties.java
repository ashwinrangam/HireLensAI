package com.hirelens.candidate.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hirelens.resume")
public class ResumeStorageProperties {

    private long maxFileSizeBytes = 5 * 1024 * 1024;
    private Storage storage = new Storage();
    private Parsing parsing = new Parsing();

    public long getMaxFileSizeBytes() {
        return maxFileSizeBytes;
    }

    public void setMaxFileSizeBytes(long maxFileSizeBytes) {
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    public Storage getStorage() {
        return storage;
    }

    public void setStorage(Storage storage) {
        this.storage = storage;
    }

    public Parsing getParsing() {
        return parsing;
    }

    public void setParsing(Parsing parsing) {
        this.parsing = parsing;
    }

    public static class Storage {
        private String type = "local";
        private String localBasePath = "./storage/resumes";
        private String minioEndpoint = "http://localhost:9000";
        private String minioAccessKey = "minioadmin";
        private String minioSecretKey = "minioadmin";
        private String minioBucket = "hirelens-documents";

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getLocalBasePath() {
            return localBasePath;
        }

        public void setLocalBasePath(String localBasePath) {
            this.localBasePath = localBasePath;
        }

        public String getMinioEndpoint() {
            return minioEndpoint;
        }

        public void setMinioEndpoint(String minioEndpoint) {
            this.minioEndpoint = minioEndpoint;
        }

        public String getMinioAccessKey() {
            return minioAccessKey;
        }

        public void setMinioAccessKey(String minioAccessKey) {
            this.minioAccessKey = minioAccessKey;
        }

        public String getMinioSecretKey() {
            return minioSecretKey;
        }

        public void setMinioSecretKey(String minioSecretKey) {
            this.minioSecretKey = minioSecretKey;
        }

        public String getMinioBucket() {
            return minioBucket;
        }

        public void setMinioBucket(String minioBucket) {
            this.minioBucket = minioBucket;
        }
    }

    public static class Parsing {
        private boolean enabled = true;
        private boolean workerEnabled = true;
        private boolean syncDispatch = true;
        private String queueName = "resume-parsing-queue";
        private int maxPublishAttempts = 2;
        private int maxRetries = 2;
        private long pollIntervalMs = 2000;
        private int minExtractedPdfTextLength = 32;
        private Ocr ocr = new Ocr();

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

        public int getMaxPublishAttempts() {
            return maxPublishAttempts;
        }

        public void setMaxPublishAttempts(int maxPublishAttempts) {
            this.maxPublishAttempts = maxPublishAttempts;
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

        public int getMinExtractedPdfTextLength() {
            return minExtractedPdfTextLength;
        }

        public void setMinExtractedPdfTextLength(int minExtractedPdfTextLength) {
            this.minExtractedPdfTextLength = minExtractedPdfTextLength;
        }

        public Ocr getOcr() {
            return ocr;
        }

        public void setOcr(Ocr ocr) {
            this.ocr = ocr;
        }
    }

    public static class Ocr {
        private boolean placeholderEnabled = false;

        public boolean isPlaceholderEnabled() {
            return placeholderEnabled;
        }

        public void setPlaceholderEnabled(boolean placeholderEnabled) {
            this.placeholderEnabled = placeholderEnabled;
        }
    }
}
