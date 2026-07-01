package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.entity.RemoteStatus;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;

public record CreateManualJobRequest(
        @NotBlank String title,
        @NotBlank String companyName,
        String location,
        String description,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String salaryCurrency,
        List<String> skills,
        EmploymentType employmentType,
        RemoteStatus remoteStatus,
        String applyUrl,
        JobStatus status,
        String externalSourceId) {}
