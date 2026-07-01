package com.hirelens.search.job;

import com.hirelens.jobs.search.JobSearchFilterCriteria;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class JobSemanticSearchQueryBuilder {

    public Map<String, Object> build(JobSearchFilterCriteria criteria, float[] queryVector, int knnCandidates) {
        Map<String, Object> body = new HashMap<>();
        body.put("from", criteria.page() * criteria.size());
        body.put("size", criteria.size());
        body.put("track_total_hits", true);

        List<Object> filter = JobKeywordSearchQueryBuilder.buildFilters(criteria);

        Map<String, Object> knnField = new HashMap<>();
        knnField.put("vector", queryVector);
        knnField.put("k", knnCandidates);

        Map<String, Object> bool = new HashMap<>();
        bool.put("must", List.of(Map.of("knn", Map.of("embedding", knnField))));
        if (!filter.isEmpty()) {
            bool.put("filter", filter);
        }

        body.put("query", Map.of("bool", bool));
        body.put("sort", JobKeywordSearchQueryBuilder.buildSort(criteria));
        return body;
    }
}
