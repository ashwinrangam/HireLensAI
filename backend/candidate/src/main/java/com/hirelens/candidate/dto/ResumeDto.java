package com.hirelens.candidate.dto;

import com.hirelens.candidate.entity.ResumeFileType;
import com.hirelens.candidate.entity.ResumeParsedStatus;
import java.time.Instant;

/** Placeholder DTO for resume metadata responses. */
public record ResumeDto(
        Long id,
        Long candidateId,
        String fileName,
        String fileUrl,
        ResumeFileType fileType,
        ResumeParsedStatus parsedStatus,
        Instant uploadedAt,
        String extractedText,
        String parsingErrorReason,
        boolean active) {}
