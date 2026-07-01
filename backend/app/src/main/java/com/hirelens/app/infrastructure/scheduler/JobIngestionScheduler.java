package com.hirelens.app.infrastructure.scheduler;

import com.hirelens.jobs.config.JobIngestionProperties;
import com.hirelens.jobs.ingestion.JobIngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "hirelens.jobs.ingestion", name = "scheduler-enabled", havingValue = "true")
public class JobIngestionScheduler {

    private static final Logger log = LoggerFactory.getLogger(JobIngestionScheduler.class);

    private final JobIngestionProperties properties;
    private final JobIngestionService ingestionService;

    public JobIngestionScheduler(
            JobIngestionProperties properties, JobIngestionService ingestionService) {
        this.properties = properties;
        this.ingestionService = ingestionService;
    }

    @Scheduled(cron = "${hirelens.jobs.ingestion.scheduler-cron:0 0 */6 * * *}")
    public void runAdzunaIngestion() {
        if (!properties.isEnabled() || !properties.getAdzuna().isEnabled()) {
            return;
        }
        log.info("Scheduled Adzuna job ingestion started");
        ingestionService.triggerAdzunaIngestion();
    }
}
