package com.hirelens.jobs.dto;

import com.hirelens.candidate.entity.Resume;
import java.time.Instant;

public record ResumeMetadata(
        Long id, String fileName, String fileType, String parsedStatus, Instant uploadedAt) {

    public static ResumeMetadata from(Resume resume) {
        return new ResumeMetadata(
                resume.getId(),
                resume.getFileName(),
                resume.getFileType().name(),
                resume.getParsedStatus().name(),
                resume.getUploadedAt());
    }
}
