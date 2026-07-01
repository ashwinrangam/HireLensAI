package com.hirelens.candidate.queue;

public record ResumeParsingJobMessage(
        Long resumeId, Long candidateId, String objectKey, String fileType) {}
