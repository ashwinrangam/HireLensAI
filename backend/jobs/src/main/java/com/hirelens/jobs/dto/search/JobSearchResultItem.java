package com.hirelens.jobs.dto.search;

import com.hirelens.jobs.entity.ExperienceLevel;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.RemoteStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record JobSearchResultItem(
        Long jobId,
        String title,
        String company,
        String location,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String salaryCurrency,
        List<String> skills,
        ExperienceLevel experienceLevel,
        RemoteStatus remoteStatus,
        Instant postedDate,
        JobSourceType source) {}
