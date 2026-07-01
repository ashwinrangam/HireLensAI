package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.JobIngestionRun;
import com.hirelens.jobs.entity.JobIngestionRunStatus;
import com.hirelens.jobs.entity.JobSourceType;
import java.time.Instant;

public record JobIngestionRunResponse(
        Long id,
        JobSourceType sourceType,
        JobIngestionRunStatus status,
        int fetchedCount,
        int createdCount,
        int updatedCount,
        int skippedCount,
        int failedCount,
        Instant startedAt,
        Instant completedAt,
        String errorSummary) {

    public static JobIngestionRunResponse from(JobIngestionRun run) {
        return new JobIngestionRunResponse(
                run.getId(),
                run.getSourceType(),
                run.getStatus(),
                run.getFetchedCount(),
                run.getCreatedCount(),
                run.getUpdatedCount(),
                run.getSkippedCount(),
                run.getFailedCount(),
                run.getStartedAt(),
                run.getCompletedAt(),
                run.getErrorSummary());
    }
}
