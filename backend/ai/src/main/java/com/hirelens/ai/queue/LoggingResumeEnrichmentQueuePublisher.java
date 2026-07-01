package com.hirelens.ai.queue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.ai.config.AiEnrichmentProperties;
import com.hirelens.ai.enrichment.ResumeEnrichmentPipelineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnMissingBean(name = "redisResumeEnrichmentQueuePublisher")
public class LoggingResumeEnrichmentQueuePublisher implements ResumeEnrichmentQueuePublisher {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingResumeEnrichmentQueuePublisher.class);

    private final ObjectMapper objectMapper;
    private final AiEnrichmentProperties properties;
    private final ResumeEnrichmentPipelineService pipelineService;

    public LoggingResumeEnrichmentQueuePublisher(
            ObjectMapper objectMapper,
            AiEnrichmentProperties properties,
            ResumeEnrichmentPipelineService pipelineService) {
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.pipelineService = pipelineService;
    }

    @Override
    public void publish(ResumeEnrichmentJobMessage message) {
        if (!properties.isEnabled()) {
            return;
        }
        try {
            log.info(
                    "Resume enrichment job queued (log fallback): {}",
                    objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException ex) {
            log.warn(
                    "Failed to serialize enrichment job message for resume {}", message.resumeId());
        }

        if (properties.isSyncDispatch()) {
            pipelineService.processEnrichmentJob(message);
        }
    }
}
