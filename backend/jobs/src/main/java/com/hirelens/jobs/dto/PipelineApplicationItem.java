package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import java.math.BigDecimal;
import java.time.Instant;

public record PipelineApplicationItem(
        Long applicationId,
        Long candidateId,
        String candidateName,
        Long jobId,
        String jobTitle,
        PipelineStage stage,
        BigDecimal matchScore,
        Instant appliedAt) {

    public static PipelineApplicationItem from(JobApplication application) {
        return new PipelineApplicationItem(
                application.getId(),
                application.getCandidate().getId(),
                application.getCandidate().getFirstName()
                        + " "
                        + application.getCandidate().getLastName(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getStage(),
                application.getMatchScore(),
                application.getAppliedAt());
    }
}
