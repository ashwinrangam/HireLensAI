package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.ApplicationStatus;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import java.math.BigDecimal;
import java.time.Instant;

public record CandidateListItem(
        Long applicationId,
        Long candidateId,
        String firstName,
        String lastName,
        String headline,
        Long jobId,
        String jobTitle,
        PipelineStage stage,
        ApplicationStatus status,
        BigDecimal matchScore,
        Instant appliedAt) {

    public static CandidateListItem from(JobApplication application) {
        return new CandidateListItem(
                application.getId(),
                application.getCandidate().getId(),
                application.getCandidate().getFirstName(),
                application.getCandidate().getLastName(),
                application.getCandidate().getHeadline(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getStage(),
                application.getStatus(),
                application.getMatchScore(),
                application.getAppliedAt());
    }
}
