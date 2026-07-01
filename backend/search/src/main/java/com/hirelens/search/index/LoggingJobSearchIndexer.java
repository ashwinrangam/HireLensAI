package com.hirelens.search.index;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.jobs.config.JobIngestionProperties;
import com.hirelens.jobs.entity.Job;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LoggingJobSearchIndexer implements JobSearchIndexer {

    private static final Logger log = LoggerFactory.getLogger(LoggingJobSearchIndexer.class);

    private final ObjectMapper objectMapper;
    private final JobIngestionProperties properties;

    public LoggingJobSearchIndexer(ObjectMapper objectMapper, JobIngestionProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @Override
    public void indexJob(Job job) {
        try {
            Map<String, Object> document = buildDocument(job);
            log.info(
                    "Indexed job {} into search index {} (log fallback): {}",
                    job.getId(),
                    properties.getJobsIndex(),
                    objectMapper.writeValueAsString(document));
        } catch (Exception ex) {
            throw new com.hirelens.search.exception.EmbeddingProcessingException(
                    "Failed to log job search index document", ex);
        }
    }

    static Map<String, Object> buildDocument(Job job) {
        Map<String, Object> document = new HashMap<>();
        document.put("jobId", job.getId());
        document.put("title", job.getTitle());
        document.put("companyName", job.getCompanyName());
        document.put("location", job.getLocation());
        document.put("description", job.getDescription());
        document.put("skills", job.getSkills());
        document.put("employmentType", job.getEmploymentType() != null ? job.getEmploymentType().name() : null);
        document.put("remoteStatus", job.getRemoteStatus() != null ? job.getRemoteStatus().name() : null);
        document.put("sourceType", job.getSourceType().name());
        document.put("externalSourceId", job.getExternalSourceId());
        document.put("applyUrl", job.getApplyUrl());
        document.put("status", job.getStatus().name());
        document.put("salaryMin", job.getSalaryMin());
        document.put("salaryMax", job.getSalaryMax());
        document.put("postedAt", job.getPostedAt());
        return document;
    }
}
