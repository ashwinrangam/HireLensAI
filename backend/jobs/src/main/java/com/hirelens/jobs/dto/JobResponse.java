package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.entity.RemoteStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record JobResponse(
        Long id,
        Long companyId,
        String companyName,
        Long employerId,
        JobSourceType sourceType,
        String externalSourceId,
        String title,
        String description,
        String location,
        EmploymentType employmentType,
        RemoteStatus remoteStatus,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String salaryCurrency,
        List<String> skills,
        JobStatus status,
        String applyUrl,
        Instant postedAt) {

    public static JobResponse from(Job job) {
        return new JobResponse(
                job.getId(),
                job.getCompany().getId(),
                job.getCompanyName(),
                job.getEmployerId(),
                job.getSourceType(),
                job.getExternalSourceId(),
                job.getTitle(),
                job.getDescription(),
                job.getLocation(),
                job.getEmploymentType(),
                job.getRemoteStatus(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getSalaryCurrency(),
                job.getSkills(),
                job.getStatus(),
                job.getApplyUrl(),
                job.getPostedAt());
    }
}
