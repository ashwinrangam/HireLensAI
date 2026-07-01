package com.hirelens.jobs.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hirelens.jobs.ingestion")
public class JobIngestionProperties {

    private boolean enabled = true;
    private boolean schedulerEnabled = false;
    private String schedulerCron = "0 0 */6 * * *";
    private String jobsIndex = "hirelens-jobs";
    private Adzuna adzuna = new Adzuna();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isSchedulerEnabled() {
        return schedulerEnabled;
    }

    public void setSchedulerEnabled(boolean schedulerEnabled) {
        this.schedulerEnabled = schedulerEnabled;
    }

    public String getSchedulerCron() {
        return schedulerCron;
    }

    public void setSchedulerCron(String schedulerCron) {
        this.schedulerCron = schedulerCron;
    }

    public String getJobsIndex() {
        return jobsIndex;
    }

    public void setJobsIndex(String jobsIndex) {
        this.jobsIndex = jobsIndex;
    }

    public Adzuna getAdzuna() {
        return adzuna;
    }

    public void setAdzuna(Adzuna adzuna) {
        this.adzuna = adzuna;
    }

    public static class Adzuna {
        private boolean enabled = true;
        private String appId = "";
        private String appKey = "";
        private String country = "us";
        private String query = "software engineer";
        private int maxResults = 50;
        private String baseUrl = "https://api.adzuna.com/v1/api";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getAppId() {
            return appId;
        }

        public void setAppId(String appId) {
            this.appId = appId;
        }

        public String getAppKey() {
            return appKey;
        }

        public void setAppKey(String appKey) {
            this.appKey = appKey;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getQuery() {
            return query;
        }

        public void setQuery(String query) {
            this.query = query;
        }

        public int getMaxResults() {
            return maxResults;
        }

        public void setMaxResults(int maxResults) {
            this.maxResults = maxResults;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public boolean hasCredentials() {
            return appId != null
                    && !appId.isBlank()
                    && appKey != null
                    && !appKey.isBlank();
        }
    }
}
