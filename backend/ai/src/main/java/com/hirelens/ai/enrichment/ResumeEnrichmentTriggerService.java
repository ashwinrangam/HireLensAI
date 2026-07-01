package com.hirelens.ai.enrichment;

import com.hirelens.ai.config.AiEnrichmentProperties;
import com.hirelens.ai.queue.ResumeEnrichmentJobMessage;
import com.hirelens.ai.queue.ResumeEnrichmentQueuePublisher;
import com.hirelens.common.enrichment.ResumeEnrichmentTrigger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ResumeEnrichmentTriggerService implements ResumeEnrichmentTrigger {

    private static final Logger log = LoggerFactory.getLogger(ResumeEnrichmentTriggerService.class);

    private final AiEnrichmentProperties properties;
    private final ResumeEnrichmentPipelineService pipelineService;
    private final ResumeEnrichmentQueuePublisher queuePublisher;

    public ResumeEnrichmentTriggerService(
            AiEnrichmentProperties properties,
            ResumeEnrichmentPipelineService pipelineService,
            ResumeEnrichmentQueuePublisher queuePublisher) {
        this.properties = properties;
        this.pipelineService = pipelineService;
        this.queuePublisher = queuePublisher;
    }

    @Override
    public void onResumeParsed(Long resumeId, Long candidateId) {
        if (!properties.isEnabled()) {
            log.debug("Resume enrichment disabled; skipping resume {}", resumeId);
            return;
        }

        try {
            pipelineService.queueEnrichmentJob(resumeId, candidateId);
            queuePublisher.publish(new ResumeEnrichmentJobMessage(resumeId, candidateId));
        } catch (Exception ex) {
            log.warn(
                    "Failed to trigger enrichment for resume {} candidate {}: {}",
                    resumeId,
                    candidateId,
                    ex.getMessage(),
                    ex);
        }
    }
}
