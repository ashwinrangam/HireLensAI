package com.hirelens.jobs.ingestion;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.entity.RemoteStatus;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JobNormalizationMapperTest {

    private JobNormalizationMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new JobNormalizationMapper();
    }

    @Test
    void mapsAdzunaPayloadIntoNormalizedRecord() {
        NormalizedJobRecord record =
                mapper.fromAdzunaPayload(
                        new AdzunaJobPayload(
                                "123",
                                "Backend Engineer",
                                "Acme",
                                "Remote",
                                "Build APIs",
                                new BigDecimal("100000"),
                                new BigDecimal("130000"),
                                "USD",
                                List.of("Java"),
                                "full_time",
                                "https://example.com/apply"));

        assertThat(record.sourceType()).isEqualTo(JobSourceType.ADZUNA);
        assertThat(record.externalSourceId()).isEqualTo("123");
        assertThat(record.title()).isEqualTo("Backend Engineer");
        assertThat(record.companyName()).isEqualTo("Acme");
        assertThat(record.remoteStatus()).isEqualTo(RemoteStatus.REMOTE);
        assertThat(record.status()).isEqualTo(JobStatus.ACTIVE);
        assertThat(record.employmentType()).isEqualTo(EmploymentType.FULL_TIME);
    }

    @Test
    void mapsManualCommandIntoNormalizedRecord() {
        NormalizedJobRecord record =
                mapper.toManualRecord(
                        new CreateManualJobCommand(
                                "Data Engineer",
                                "HireLens Labs",
                                "New York, NY",
                                "Build pipelines",
                                null,
                                null,
                                "USD",
                                List.of("Spark"),
                                EmploymentType.FULL_TIME,
                                RemoteStatus.ONSITE,
                                "https://example.com/manual",
                                JobStatus.DRAFT,
                                "manual-1"));

        assertThat(record.sourceType()).isEqualTo(JobSourceType.MANUAL);
        assertThat(record.externalSourceId()).isEqualTo("manual-1");
        assertThat(record.companyName()).isEqualTo("HireLens Labs");
    }
}
