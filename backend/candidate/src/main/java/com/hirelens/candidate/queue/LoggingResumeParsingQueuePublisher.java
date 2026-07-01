package com.hirelens.candidate.queue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.exception.ResumeQueuePublishException;
import com.hirelens.candidate.parsing.ResumeParsingPipelineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnMissingBean(name = "redisResumeParsingQueuePublisher")
public class LoggingResumeParsingQueuePublisher implements ResumeParsingQueuePublisher {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingResumeParsingQueuePublisher.class);

    private final ObjectMapper objectMapper;
    private final ResumeStorageProperties properties;
    private final ResumeParsingPipelineService parsingPipelineService;

    public LoggingResumeParsingQueuePublisher(
            ObjectMapper objectMapper,
            ResumeStorageProperties properties,
            ResumeParsingPipelineService parsingPipelineService) {
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.parsingPipelineService = parsingPipelineService;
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
            log.info(
                    "Resume parsing job queued (log fallback): {}",
                    objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException ex) {
            throw new ResumeQueuePublishException("Failed to serialize parsing job message", ex);
        }

        if (properties.getParsing().isSyncDispatch()) {
            parsingPipelineService.processParsingJob(message);
        }
    }
}
