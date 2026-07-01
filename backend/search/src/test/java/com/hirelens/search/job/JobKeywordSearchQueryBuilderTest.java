package com.hirelens.search.job;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.jobs.dto.search.JobSearchSort;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.ExperienceLevel;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.jobs.search.JobSearchFilterCriteria;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JobKeywordSearchQueryBuilderTest {

    private final JobKeywordSearchQueryBuilder builder = new JobKeywordSearchQueryBuilder();

    @Test
    void buildsKeywordQueryWithFiltersAndPagination() {
        JobSearchFilterCriteria criteria =
                new JobSearchFilterCriteria(
                        "java",
                        null,
                        "Remote",
                        RemoteStatus.REMOTE,
                        new BigDecimal("90000"),
                        new BigDecimal("150000"),
                        List.of("Spring"),
                        ExperienceLevel.SENIOR,
                        EmploymentType.FULL_TIME,
                        "Acme",
                        Instant.parse("2025-01-01T00:00:00Z"),
                        Instant.parse("2025-06-01T00:00:00Z"),
                        1,
                        10,
                        JobSearchSort.RELEVANCE);

        Map<String, Object> body = builder.build(criteria);

        assertThat(body.get("from")).isEqualTo(10);
        assertThat(body.get("size")).isEqualTo(10);

        @SuppressWarnings("unchecked")
        Map<String, Object> query = (Map<String, Object>) body.get("query");
        @SuppressWarnings("unchecked")
        Map<String, Object> bool = (Map<String, Object>) query.get("bool");
        @SuppressWarnings("unchecked")
        List<Object> filter = (List<Object>) bool.get("filter");

        assertThat(filter).isNotEmpty();
        assertThat(filter.stream().anyMatch(item -> item.toString().contains("ACTIVE"))).isTrue();
        assertThat(filter.stream().anyMatch(item -> item.toString().contains("REMOTE"))).isTrue();
    }

    @Test
    void buildsPostedDateSort() {
        JobSearchFilterCriteria criteria =
                new JobSearchFilterCriteria(
                        null,
                        null,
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
                        20,
                        JobSearchSort.POSTED_DATE);

        Map<String, Object> body = builder.build(criteria);

        @SuppressWarnings("unchecked")
        List<Object> sort = (List<Object>) body.get("sort");
        assertThat(sort.get(0).toString()).contains("postedAt");
    }
}
