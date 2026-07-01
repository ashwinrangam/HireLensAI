package com.hirelens.jobs.search;

import com.hirelens.jobs.config.JobSearchProperties;
import com.hirelens.jobs.dto.search.JobSearchFilterRequest;
import com.hirelens.jobs.dto.search.JobSearchFilters;
import com.hirelens.jobs.dto.search.JobSearchSort;
import com.hirelens.jobs.dto.search.JobSemanticSearchRequest;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class JobSearchFilterMapper {

    private final JobSearchProperties properties;

    public JobSearchFilterMapper(JobSearchProperties properties) {
        this.properties = properties;
    }

    public JobSearchFilterCriteria fromKeywordRequest(JobSearchFilterRequest request) {
        JobSearchFilters filters =
                new JobSearchFilters(
                        request.location(),
                        request.remoteStatus(),
                        request.salaryMin(),
                        request.salaryMax(),
                        normalizeSkills(request.skill()),
                        request.experienceLevel(),
                        request.employmentType(),
                        request.company(),
                        request.postedAfter(),
                        request.postedBefore());

        return new JobSearchFilterCriteria(
                normalizeKeyword(request.q()),
                null,
                filters.location(),
                filters.remoteStatus(),
                filters.salaryMin(),
                filters.salaryMax(),
                filters.skills(),
                filters.experienceLevel(),
                filters.employmentType(),
                filters.company(),
                filters.postedAfter(),
                filters.postedBefore(),
                normalizePage(request.page()),
                normalizeSize(request.size()),
                request.sort() != null ? request.sort() : JobSearchSort.RELEVANCE);
    }

    public JobSearchFilterCriteria fromSemanticRequest(JobSemanticSearchRequest request) {
        JobSearchFilters filters =
                request.filters() != null ? request.filters() : JobSearchFilters.empty();

        return new JobSearchFilterCriteria(
                null,
                normalizeKeyword(request.query()),
                filters.location(),
                filters.remoteStatus(),
                filters.salaryMin(),
                filters.salaryMax(),
                normalizeSkills(filters.skills()),
                filters.experienceLevel(),
                filters.employmentType(),
                filters.company(),
                filters.postedAfter(),
                filters.postedBefore(),
                normalizePage(request.page()),
                normalizeSize(request.size()),
                request.sort() != null ? request.sort() : JobSearchSort.RELEVANCE);
    }

    private String normalizeKeyword(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private List<String> normalizeSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return List.of();
        }
        return skills.stream()
                .filter(skill -> skill != null && !skill.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
    }

    private int normalizePage(Integer page) {
        if (page == null || page < 0) {
            return 0;
        }
        return page;
    }

    private int normalizeSize(Integer size) {
        if (size == null || size < 1) {
            return properties.getDefaultPageSize();
        }
        return Math.min(size, properties.getMaxPageSize());
    }
}
