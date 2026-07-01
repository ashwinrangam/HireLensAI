package com.hirelens.search.embedding;

import com.hirelens.common.embedding.CandidateEmbeddingTrigger;
import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.queue.CandidateEmbeddingJobMessage;
import com.hirelens.search.queue.CandidateEmbeddingQueuePublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CandidateEmbeddingTriggerService implements CandidateEmbeddingTrigger {

    private static final Logger log =
            LoggerFactory.getLogger(CandidateEmbeddingTriggerService.class);

    private final SearchEmbeddingProperties properties;
    private final CandidateEmbeddingQueuePublisher queuePublisher;

    public CandidateEmbeddingTriggerService(
            SearchEmbeddingProperties properties,
            CandidateEmbeddingQueuePublisher queuePublisher) {
        this.properties = properties;
        this.queuePublisher = queuePublisher;
    }

    @Override
    public void onEnrichmentCompleted(Long candidateId, Long resumeId, Long enrichmentId) {
        if (!properties.isEnabled()) {
            log.debug("Candidate embedding disabled; skipping candidate {}", candidateId);
            return;
        }

        try {
            queuePublisher.publish(
                    new CandidateEmbeddingJobMessage(candidateId, resumeId, enrichmentId));
        } catch (Exception ex) {
            log.warn(
                    "Failed to trigger embedding for candidate {} resume {}: {}",
                    candidateId,
                    resumeId,
                    ex.getMessage(),
                    ex);
        }
    }
}
