package com.hirelens.jobs.search;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.jobs.config.JobSearchProperties;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JobSearchFilterMapperTest {

    private JobSearchFilterMapper mapper;

    @BeforeEach
    void setUp() {
        JobSearchProperties properties = new JobSearchProperties();
        properties.setDefaultPageSize(20);
        properties.setMaxPageSize(100);
        mapper = new JobSearchFilterMapper(properties);
    }

    @Test
    void mapsKeywordRequestWithDefaults() {
        JobSearchFilterRequest request =
                new JobSearchFilterRequest(
                        "  java engineer ",
                        "Remote",
                        RemoteStatus.REMOTE,
                        new BigDecimal("100000"),
                        new BigDecimal("200000"),
                        List.of(" Java ", "Spring"),
                        ExperienceLevel.SENIOR,
                        EmploymentType.FULL_TIME,
                        "Acme",
                        Instant.parse("2025-01-01T00:00:00Z"),
                        Instant.parse("2025-12-31T23:59:59Z"),
                        null,
                        null,
                        null);

        JobSearchFilterCriteria criteria = mapper.fromKeywordRequest(request);

        assertThat(criteria.keyword()).isEqualTo("java engineer");
        assertThat(criteria.location()).isEqualTo("Remote");
        assertThat(criteria.remoteStatus()).isEqualTo(RemoteStatus.REMOTE);
        assertThat(criteria.skills()).containsExactly("Java", "Spring");
        assertThat(criteria.experienceLevel()).isEqualTo(ExperienceLevel.SENIOR);
        assertThat(criteria.page()).isZero();
        assertThat(criteria.size()).isEqualTo(20);
        assertThat(criteria.sort()).isEqualTo(JobSearchSort.RELEVANCE);
    }

    @Test
    void capsPageSizeAndNormalizesSemanticQuery() {
        JobSemanticSearchRequest request =
                new JobSemanticSearchRequest(
                        "  backend roles with kubernetes ",
                        JobSearchFilters.empty(),
                        2,
                        500,
                        JobSearchSort.POSTED_DATE);

        JobSearchFilterCriteria criteria = mapper.fromSemanticRequest(request);

        assertThat(criteria.semanticQuery()).isEqualTo("backend roles with kubernetes");
        assertThat(criteria.page()).isEqualTo(2);
        assertThat(criteria.size()).isEqualTo(100);
        assertThat(criteria.sort()).isEqualTo(JobSearchSort.POSTED_DATE);
    }
}
