package com.hirelens.app.infrastructure.queue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.parsing.ResumeParsingPipelineService;
import com.hirelens.candidate.queue.ResumeParsingJobMessage;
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
        prefix = "hirelens.resume.parsing",
        name = "worker-enabled",
        havingValue = "true",
        matchIfMissing = true)
public class ResumeParsingQueueConsumer {

    private static final Logger log = LoggerFactory.getLogger(ResumeParsingQueueConsumer.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final ResumeStorageProperties properties;
    private final ResumeParsingPipelineService parsingPipelineService;

    public ResumeParsingQueueConsumer(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            ResumeStorageProperties properties,
            ResumeParsingPipelineService parsingPipelineService) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.parsingPipelineService = parsingPipelineService;
    }

    @Scheduled(fixedDelayString = "${hirelens.resume.parsing.poll-interval-ms:2000}")
    public void consumeNextJob() {
        if (!properties.getParsing().isEnabled()) {
            return;
        }

        String payload =
                redisTemplate
                        .opsForList()
                        .rightPop(properties.getParsing().getQueueName(), Duration.ofSeconds(1));
        if (payload == null || payload.isBlank()) {
            return;
        }

        try {
            ResumeParsingJobMessage message =
                    objectMapper.readValue(payload, ResumeParsingJobMessage.class);
            parsingPipelineService.processParsingJob(message);
        } catch (Exception ex) {
            log.error("Failed to consume resume parsing queue message", ex);
        }
    }
}
