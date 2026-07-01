package com.hirelens.ai.queue;

public interface ResumeEnrichmentQueuePublisher {

    void publish(ResumeEnrichmentJobMessage message);
}
