package com.hirelens.jobs.dto;

import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.Resume;
import com.hirelens.jobs.entity.ApplicationStatus;
import com.hirelens.jobs.entity.JobApplication;
import com.hirelens.jobs.entity.PipelineStage;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CandidateProfileSummary(
        Long candidateId,
        String firstName,
        String lastName,
        String headline,
        String location,
        List<String> skills,
        String experienceSummary,
        List<ResumeMetadata> resumes,
        BigDecimal matchScore,
        ApplicationStatus status,
        PipelineStage stage,
        Long applicationId,
        Long jobId,
        String jobTitle) {

    public static CandidateProfileSummary from(
            JobApplication application, List<Resume> resumes) {
        Candidate candidate = application.getCandidate();
        return new CandidateProfileSummary(
                candidate.getId(),
                candidate.getFirstName(),
                candidate.getLastName(),
                candidate.getHeadline(),
                candidate.getLocation(),
                candidate.getSkills(),
                candidate.getExperienceSummary(),
                resumes.stream().map(ResumeMetadata::from).toList(),
                application.getMatchScore(),
                application.getStatus(),
                application.getStage(),
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle());
    }
}
