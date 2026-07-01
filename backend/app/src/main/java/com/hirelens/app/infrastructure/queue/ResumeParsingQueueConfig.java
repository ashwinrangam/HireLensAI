package com.hirelens.app.infrastructure.queue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.exception.ResumeQueuePublishException;
import com.hirelens.candidate.queue.ResumeParsingJobMessage;
import com.hirelens.candidate.queue.ResumeParsingQueuePublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
@ConditionalOnBean(StringRedisTemplate.class)
public class ResumeParsingQueueConfig {

    @Bean(name = "redisResumeParsingQueuePublisher")
    public ResumeParsingQueuePublisher redisResumeParsingQueuePublisher(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            ResumeStorageProperties properties) {
        return new RedisResumeParsingQueuePublisher(redisTemplate, objectMapper, properties);
    }

    static class RedisResumeParsingQueuePublisher implements ResumeParsingQueuePublisher {

        private static final Logger log =
                LoggerFactory.getLogger(RedisResumeParsingQueuePublisher.class);

        private final StringRedisTemplate redisTemplate;
        private final ObjectMapper objectMapper;
        private final ResumeStorageProperties properties;

        RedisResumeParsingQueuePublisher(
                StringRedisTemplate redisTemplate,
                ObjectMapper objectMapper,
                ResumeStorageProperties properties) {
            this.redisTemplate = redisTemplate;
            this.objectMapper = objectMapper;
            this.properties = properties;
        }

        @Override
        public void publish(ResumeParsingJobMessage message) {
            if (!properties.getParsing().isEnabled()) {
                log.info(
                        "Resume parsing queue disabled; skipping publish for resume {}",
                        message.resumeId());
                return;
            }
            try {
                String payload = objectMapper.writeValueAsString(message);
                redisTemplate
                        .opsForList()
                        .leftPush(properties.getParsing().getQueueName(), payload);
                log.info("Published resume parsing job for resume {}", message.resumeId());
            } catch (JsonProcessingException ex) {
                throw new ResumeQueuePublishException(
                        "Failed to serialize parsing job message", ex);
            } catch (RuntimeException ex) {
                throw new ResumeQueuePublishException("Failed to publish resume parsing job", ex);
            }
        }
    }
}
