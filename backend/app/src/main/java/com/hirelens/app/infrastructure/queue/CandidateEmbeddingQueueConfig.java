package com.hirelens.app.infrastructure.queue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.queue.CandidateEmbeddingJobMessage;
import com.hirelens.search.queue.CandidateEmbeddingQueuePublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
@ConditionalOnBean(StringRedisTemplate.class)
public class CandidateEmbeddingQueueConfig {

    @Bean(name = "redisCandidateEmbeddingQueuePublisher")
    public CandidateEmbeddingQueuePublisher redisCandidateEmbeddingQueuePublisher(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            SearchEmbeddingProperties properties) {
        return new RedisCandidateEmbeddingQueuePublisher(redisTemplate, objectMapper, properties);
    }

    static class RedisCandidateEmbeddingQueuePublisher implements CandidateEmbeddingQueuePublisher {

        private static final Logger log =
                LoggerFactory.getLogger(RedisCandidateEmbeddingQueuePublisher.class);

        private final StringRedisTemplate redisTemplate;
        private final ObjectMapper objectMapper;
        private final SearchEmbeddingProperties properties;

        RedisCandidateEmbeddingQueuePublisher(
                StringRedisTemplate redisTemplate,
                ObjectMapper objectMapper,
                SearchEmbeddingProperties properties) {
            this.redisTemplate = redisTemplate;
            this.objectMapper = objectMapper;
            this.properties = properties;
        }

        @Override
        public void publish(CandidateEmbeddingJobMessage message) {
            if (!properties.isEnabled()) {
                return;
            }
            try {
                String payload = objectMapper.writeValueAsString(message);
                redisTemplate.opsForList().leftPush(properties.getQueueName(), payload);
                log.info("Published candidate embedding job for candidate {}", message.candidateId());
            } catch (JsonProcessingException ex) {
                log.error(
                        "Failed to serialize embedding job for candidate {}",
                        message.candidateId(),
                        ex);
            }
        }
    }
}
