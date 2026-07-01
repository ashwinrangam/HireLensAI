package com.hirelens.candidate.queue;

public interface ResumeParsingQueuePublisher {

    void publish(ResumeParsingJobMessage message);
}
