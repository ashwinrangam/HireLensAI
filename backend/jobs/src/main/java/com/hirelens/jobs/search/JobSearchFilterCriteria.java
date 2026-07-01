package com.hirelens.jobs.search;

import com.hirelens.jobs.dto.search.JobSearchFilterRequest;
import com.hirelens.jobs.dto.search.JobSearchFilters;
import com.hirelens.jobs.dto.search.JobSearchSort;
import com.hirelens.jobs.dto.search.JobSemanticSearchRequest;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.ExperienceLevel;
import com.hirelens.jobs.entity.RemoteStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record JobSearchFilterCriteria(
        String keyword,
        String semanticQuery,
        String location,
        RemoteStatus remoteStatus,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        List<String> skills,
        ExperienceLevel experienceLevel,
        EmploymentType employmentType,
        String company,
        Instant postedAfter,
        Instant postedBefore,
        int page,
        int size,
        JobSearchSort sort) {

    public boolean isKeywordSearch() {
        return semanticQuery == null || semanticQuery.isBlank();
    }

    public JobSearchSort resolvedSort() {
        return sort != null ? sort : JobSearchSort.RELEVANCE;
    }
}
