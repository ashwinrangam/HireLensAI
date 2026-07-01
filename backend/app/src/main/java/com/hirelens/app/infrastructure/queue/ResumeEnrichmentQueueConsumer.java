package com.hirelens.app.infrastructure.queue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.ai.config.AiEnrichmentProperties;
import com.hirelens.ai.enrichment.ResumeEnrichmentPipelineService;
import com.hirelens.ai.queue.ResumeEnrichmentJobMessage;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBean(StringRedisTemplate.class)
@ConditionalOnProperty(
        prefix = "hirelens.ai.enrichment",
        name = "worker-enabled",
        havingValue = "true",
        matchIfMissing = true)
public class ResumeEnrichmentQueueConsumer {

    private static final Logger log = LoggerFactory.getLogger(ResumeEnrichmentQueueConsumer.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final AiEnrichmentProperties properties;
    private final ResumeEnrichmentPipelineService pipelineService;

    public ResumeEnrichmentQueueConsumer(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            AiEnrichmentProperties properties,
            ResumeEnrichmentPipelineService pipelineService) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.pipelineService = pipelineService;
    }

    @Scheduled(fixedDelayString = "${hirelens.ai.enrichment.poll-interval-ms:2000}")
    public void consumeNextJob() {
        if (!properties.isEnabled()) {
            return;
        }

        String payload =
                redisTemplate
                        .opsForList()
                        .rightPop(properties.getQueueName(), Duration.ofSeconds(1));
        if (payload == null || payload.isBlank()) {
            return;
        }

        try {
            ResumeEnrichmentJobMessage message =
                    objectMapper.readValue(payload, ResumeEnrichmentJobMessage.class);
            pipelineService.processEnrichmentJob(message);
        } catch (Exception ex) {
            log.error("Failed to consume resume enrichment queue message", ex);
        }
    }
}
