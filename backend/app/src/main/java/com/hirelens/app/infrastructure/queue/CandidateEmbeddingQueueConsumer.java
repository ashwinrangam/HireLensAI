package com.hirelens.app.infrastructure.queue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.embedding.CandidateEmbeddingPipelineService;
import com.hirelens.search.queue.CandidateEmbeddingJobMessage;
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
        prefix = "hirelens.search.embedding",
        name = "worker-enabled",
        havingValue = "true",
        matchIfMissing = true)
public class CandidateEmbeddingQueueConsumer {

    private static final Logger log = LoggerFactory.getLogger(CandidateEmbeddingQueueConsumer.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SearchEmbeddingProperties properties;
    private final CandidateEmbeddingPipelineService pipelineService;

    public CandidateEmbeddingQueueConsumer(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            SearchEmbeddingProperties properties,
            CandidateEmbeddingPipelineService pipelineService) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.pipelineService = pipelineService;
    }

    @Scheduled(fixedDelayString = "${hirelens.search.embedding.poll-interval-ms:2000}")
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
            CandidateEmbeddingJobMessage message =
                    objectMapper.readValue(payload, CandidateEmbeddingJobMessage.class);
            pipelineService.processEmbeddingJob(message);
        } catch (Exception ex) {
            log.error("Failed to consume candidate embedding queue message", ex);
        }
    }
}
