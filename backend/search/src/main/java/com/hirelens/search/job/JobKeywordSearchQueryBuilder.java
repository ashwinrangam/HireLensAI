package com.hirelens.search.job;

import com.hirelens.jobs.dto.search.JobSearchSort;
import com.hirelens.jobs.search.JobSearchFilterCriteria;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class JobKeywordSearchQueryBuilder {

    public Map<String, Object> build(JobSearchFilterCriteria criteria) {
        Map<String, Object> body = new HashMap<>();
        body.put("from", criteria.page() * criteria.size());
        body.put("size", criteria.size());
        body.put("track_total_hits", true);

        Map<String, Object> bool = new HashMap<>();
        List<Object> must = new ArrayList<>();
        List<Object> filter = buildFilters(criteria);

        if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
            Map<String, Object> multiMatch = new HashMap<>();
            multiMatch.put("query", criteria.keyword());
            multiMatch.put("fields", List.of("title^3", "companyName^2", "description", "skills", "location"));
            multiMatch.put("type", "best_fields");
            multiMatch.put("fuzziness", "AUTO");
            must.add(Map.of("multi_match", multiMatch));
        } else {
            must.add(Map.of("match_all", Map.of()));
        }

        bool.put("must", must);
        if (!filter.isEmpty()) {
            bool.put("filter", filter);
        }
        body.put("query", Map.of("bool", bool));
        body.put("sort", buildSort(criteria));
        return body;
    }

    static List<Object> buildFilters(JobSearchFilterCriteria criteria) {
        List<Object> filter = new ArrayList<>();
        filter.add(Map.of("term", Map.of("status", "ACTIVE")));

        if (criteria.location() != null && !criteria.location().isBlank()) {
            filter.add(
                    Map.of(
                            "wildcard",
                            Map.of("location", Map.of("value", "*" + criteria.location().toLowerCase(Locale.ROOT) + "*", "case_insensitive", true))));
        }
        if (criteria.remoteStatus() != null) {
            filter.add(Map.of("term", Map.of("remoteStatus", criteria.remoteStatus().name())));
        }
        if (criteria.employmentType() != null) {
            filter.add(Map.of("term", Map.of("employmentType", criteria.employmentType().name())));
        }
        if (criteria.company() != null && !criteria.company().isBlank()) {
            filter.add(
                    Map.of(
                            "wildcard",
                            Map.of(
                                    "companyName",
                                    Map.of(
                                            "value",
                                            "*" + criteria.company().toLowerCase(Locale.ROOT) + "*",
                                            "case_insensitive",
                                            true))));
        }
        if (criteria.salaryMin() != null) {
            filter.add(Map.of("range", Map.of("salaryMax", Map.of("gte", criteria.salaryMin()))));
        }
        if (criteria.salaryMax() != null) {
            filter.add(Map.of("range", Map.of("salaryMin", Map.of("lte", criteria.salaryMax()))));
        }
        if (!criteria.skills().isEmpty()) {
            for (String skill : criteria.skills()) {
                filter.add(Map.of("term", Map.of("skills", skill.toLowerCase(Locale.ROOT))));
            }
        }
        if (criteria.postedAfter() != null) {
            filter.add(Map.of("range", Map.of("postedAt", Map.of("gte", criteria.postedAfter().toString()))));
        }
        if (criteria.postedBefore() != null) {
            filter.add(Map.of("range", Map.of("postedAt", Map.of("lte", criteria.postedBefore().toString()))));
        }
        if (criteria.experienceLevel() != null) {
            filter.add(
                    Map.of(
                            "multi_match",
                            Map.of(
                                    "query",
                                    criteria.experienceLevel().name().toLowerCase(Locale.ROOT),
                                    "fields",
                                    List.of("title", "description"),
                                    "type",
                                    "phrase_prefix")));
        }
        return filter;
    }

    static List<Object> buildSort(JobSearchFilterCriteria criteria) {
        if (criteria.resolvedSort() == JobSearchSort.POSTED_DATE) {
            return List.of(Map.of("postedAt", Map.of("order", "desc", "missing", "_last")));
        }
        return List.of(Map.of("_score", Map.of("order", "desc")));
    }
}
