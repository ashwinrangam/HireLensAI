package com.hirelens.search.recommendation.dto;

import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.search.matching.JobMatchFilter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record RecommendationJobFilter(
        String location,
        RemoteStatus remote,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        List<String> skills,
        String experienceLevel,
        EmploymentType employmentType,
        Instant postedSince) {

    public JobMatchFilter toJobMatchFilter() {
        return new JobMatchFilter(location, remote, salaryMin, skills, experienceLevel);
    }

    public static RecommendationJobFilter empty() {
        return new RecommendationJobFilter(
                null, null, null, null, List.of(), null, null, null);
    }
}
