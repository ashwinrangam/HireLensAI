package com.hirelens.search.queue;

public interface CandidateEmbeddingQueuePublisher {

    void publish(CandidateEmbeddingJobMessage message);
}
