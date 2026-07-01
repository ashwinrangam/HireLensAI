package com.hirelens.app.infrastructure.queue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.ai.config.AiEnrichmentProperties;
import com.hirelens.ai.queue.ResumeEnrichmentJobMessage;
import com.hirelens.ai.queue.ResumeEnrichmentQueuePublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
@ConditionalOnBean(StringRedisTemplate.class)
public class ResumeEnrichmentQueueConfig {

    @Bean(name = "redisResumeEnrichmentQueuePublisher")
    public ResumeEnrichmentQueuePublisher redisResumeEnrichmentQueuePublisher(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            AiEnrichmentProperties properties) {
        return new RedisResumeEnrichmentQueuePublisher(redisTemplate, objectMapper, properties);
    }

    static class RedisResumeEnrichmentQueuePublisher implements ResumeEnrichmentQueuePublisher {

        private static final Logger log =
                LoggerFactory.getLogger(RedisResumeEnrichmentQueuePublisher.class);

        private final StringRedisTemplate redisTemplate;
        private final ObjectMapper objectMapper;
        private final AiEnrichmentProperties properties;

        RedisResumeEnrichmentQueuePublisher(
                StringRedisTemplate redisTemplate,
                ObjectMapper objectMapper,
                AiEnrichmentProperties properties) {
            this.redisTemplate = redisTemplate;
            this.objectMapper = objectMapper;
            this.properties = properties;
        }

        @Override
        public void publish(ResumeEnrichmentJobMessage message) {
            if (!properties.isEnabled()) {
                return;
            }
            try {
                String payload = objectMapper.writeValueAsString(message);
                redisTemplate.opsForList().leftPush(properties.getQueueName(), payload);
                log.info("Published resume enrichment job for resume {}", message.resumeId());
            } catch (JsonProcessingException ex) {
                log.error(
                        "Failed to serialize enrichment job for resume {}", message.resumeId(), ex);
            }
        }
    }
}
