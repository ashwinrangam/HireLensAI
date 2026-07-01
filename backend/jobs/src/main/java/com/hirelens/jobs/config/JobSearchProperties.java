package com.hirelens.jobs.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hirelens.jobs.search")
public class JobSearchProperties {

    private int defaultPageSize = 20;
    private int maxPageSize = 100;
    private int semanticKnnCandidates = 200;

    public int getDefaultPageSize() {
        return defaultPageSize;
    }

    public void setDefaultPageSize(int defaultPageSize) {
        this.defaultPageSize = defaultPageSize;
    }

    public int getMaxPageSize() {
        return maxPageSize;
    }

    public void setMaxPageSize(int maxPageSize) {
        this.maxPageSize = maxPageSize;
    }

    public int getSemanticKnnCandidates() {
        return semanticKnnCandidates;
    }

    public void setSemanticKnnCandidates(int semanticKnnCandidates) {
        this.semanticKnnCandidates = semanticKnnCandidates;
    }
}
