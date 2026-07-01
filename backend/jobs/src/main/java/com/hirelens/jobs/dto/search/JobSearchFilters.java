package com.hirelens.jobs.dto.search;

import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.ExperienceLevel;
import com.hirelens.jobs.entity.RemoteStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record JobSearchFilters(
        String location,
        RemoteStatus remoteStatus,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        List<String> skills,
        ExperienceLevel experienceLevel,
        EmploymentType employmentType,
        String company,
        Instant postedAfter,
        Instant postedBefore) {

    public static JobSearchFilters empty() {
        return new JobSearchFilters(
                null, null, null, null, List.of(), null, null, null, null, null);
    }
}
