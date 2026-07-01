package com.hirelens.jobs.ingestion;

import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.entity.RemoteStatus;
import java.math.BigDecimal;
import java.util.List;

public record CreateEmployerJobCommand(
        String title,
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
