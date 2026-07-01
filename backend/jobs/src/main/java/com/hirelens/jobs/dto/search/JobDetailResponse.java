package com.hirelens.jobs.dto.search;

import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.ExperienceLevel;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.RemoteStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record JobDetailResponse(
        Long jobId,
        String title,
        String company,
        String description,
        String location,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String salaryCurrency,
        List<String> skills,
        ExperienceLevel experienceLevel,
        RemoteStatus remoteStatus,
        EmploymentType employmentType,
        Instant postedDate,
        JobSourceType source,
        String applyUrl) {}
