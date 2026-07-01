package com.hirelens.jobs.dto;

import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.JobStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Placeholder DTO for job posting responses. */
public record JobDto(
        Long id,
        Long companyId,
        String title,
        String description,
        String location,
        EmploymentType employmentType,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String salaryCurrency,
        List<String> skills,
        JobStatus status,
        Instant postedAt) {}
