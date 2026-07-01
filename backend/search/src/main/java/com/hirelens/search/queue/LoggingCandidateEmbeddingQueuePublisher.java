package com.hirelens.search.queue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.embedding.CandidateEmbeddingPipelineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnMissingBean(name = "redisCandidateEmbeddingQueuePublisher")
public class LoggingCandidateEmbeddingQueuePublisher implements CandidateEmbeddingQueuePublisher {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingCandidateEmbeddingQueuePublisher.class);

    private final ObjectMapper objectMapper;
    private final SearchEmbeddingProperties properties;
    private final CandidateEmbeddingPipelineService pipelineService;

    public LoggingCandidateEmbeddingQueuePublisher(
            ObjectMapper objectMapper,
            SearchEmbeddingProperties properties,
            CandidateEmbeddingPipelineService pipelineService) {
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.pipelineService = pipelineService;
    }

    @Override
    public void publish(CandidateEmbeddingJobMessage message) {
        if (!properties.isEnabled()) {
            return;
        }
        try {
            log.info(
                    "Candidate embedding job queued (log fallback): {}",
                    objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException ex) {
            log.warn(
                    "Failed to serialize embedding job message for candidate {}",
                    message.candidateId());
        }

        if (properties.isSyncDispatch()) {
            pipelineService.processEmbeddingJob(message);
        }
    }
}
