package com.hirelens.search.job;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.jobs.dto.search.JobSearchSort;
import com.hirelens.jobs.search.JobSearchFilterCriteria;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JobSemanticSearchQueryBuilderTest {

    private final JobSemanticSearchQueryBuilder builder = new JobSemanticSearchQueryBuilder();

    @Test
    void buildsKnnQueryWithFilters() {
        JobSearchFilterCriteria criteria =
                new JobSearchFilterCriteria(
                        null,
                        "kubernetes platform engineer",
                        null,
                        null,
                        null,
                        null,
                        List.of(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        0,
                        5,
                        JobSearchSort.RELEVANCE);

        float[] vector = new float[] {0.1f, 0.2f, 0.3f};
        Map<String, Object> body = builder.build(criteria, vector, 50);

        assertThat(body.get("size")).isEqualTo(5);
        assertThat(body.toString()).contains("knn");
        assertThat(body.toString()).contains("embedding");
    }
}
