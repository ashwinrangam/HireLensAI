package com.hirelens.jobs.ingestion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.hirelens.employer.entity.Company;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.repository.JobRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JobDeduplicationServiceTest {

    @Mock private JobRepository jobRepository;

    private JobDeduplicationService deduplicationService;

    @BeforeEach
    void setUp() {
        deduplicationService = new JobDeduplicationService(jobRepository);
    }

    @Test
    void findsExistingJobByExternalSourceId() {
        Job existing = new Job();
        existing.setId(10L);
        when(jobRepository.findBySourceTypeAndExternalSourceId(JobSourceType.ADZUNA, "abc-1"))
                .thenReturn(Optional.of(existing));

        NormalizedJobRecord record =
                new NormalizedJobRecord(
                        JobSourceType.ADZUNA,
                        "abc-1",
                        "Engineer",
                        "Acme",
                        null,
                        null,
                        "Remote",
                        "Desc",
                        null,
                        null,
                        "USD",
                        List.of(),
                        EmploymentType.FULL_TIME,
                        null,
                        "https://example.com/apply",
                        JobStatus.ACTIVE);

        assertThat(deduplicationService.findExistingJob(record, 1L)).contains(existing);
    }

    @Test
    void detectsUnchangedJobContent() {
        Company company = new Company();
        company.setId(5L);

        Job existing = new Job();
        existing.setCompany(company);
        existing.setTitle("Engineer");
        existing.setLocation("Remote");
        existing.setDescription("Build APIs");
        existing.setApplyUrl("https://example.com/apply");
        existing.setStatus(JobStatus.ACTIVE);
        existing.setEmploymentType(EmploymentType.FULL_TIME);
        existing.setSalaryCurrency("USD");
        existing.setSkills(List.of("Java"));

        NormalizedJobRecord record =
                new NormalizedJobRecord(
                        JobSourceType.ADZUNA,
                        "abc-1",
                        "Engineer",
                        "Acme",
                        5L,
                        null,
                        "Remote",
                        "Build APIs",
                        null,
                        null,
                        "USD",
                        List.of("Java"),
                        EmploymentType.FULL_TIME,
                        null,
                        "https://example.com/apply",
                        JobStatus.ACTIVE);

        assertThat(deduplicationService.isUnchanged(existing, record, 5L)).isTrue();
    }

    @Test
    void detectsUnchangedAdzunaPlaceholderAfterPersistShape() {
        JobNormalizationMapper mapper = new JobNormalizationMapper();
        NormalizedJobRecord record =
                mapper.fromAdzunaPayload(
                        new AdzunaJobPayload(
                                "adzuna-placeholder-1",
                                "Senior Java Engineer",
                                "Acme Hiring",
                                "Remote",
                                "Build backend services with Spring Boot and PostgreSQL.",
                                new BigDecimal("120000"),
                                new BigDecimal("150000"),
                                "USD",
                                List.of("Java", "Spring Boot"),
                                "full_time",
                                "https://example.com/jobs/adzuna-placeholder-1"));

        Company company = new Company();
        company.setId(5L);
        company.setName("Acme Hiring");

        Job existing = new Job();
        existing.setCompany(company);
        mapper.applyToEntity(existing, record, company);
        existing.setSalaryMin(new BigDecimal("120000.00"));
        existing.setSalaryMax(new BigDecimal("150000.00"));

        assertThat(deduplicationService.isUnchanged(existing, record, 5L)).isTrue();
    }
}
