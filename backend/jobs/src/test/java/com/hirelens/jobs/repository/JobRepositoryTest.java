package com.hirelens.jobs.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.employer.entity.Company;
import com.hirelens.employer.repository.CompanyRepository;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobStatus;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = JobRepositoryTestApplication.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JobRepositoryTest {

    @Autowired private TestEntityManager entityManager;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private JobRepository jobRepository;

    @Test
    void savesJobLinkedToCompany() {
        Company company = new Company();
        company.setName("Acme Hiring");
        company = companyRepository.save(company);

        Job job = new Job();
        job.setCompany(company);
        job.setTitle("Senior Java Developer");
        job.setDescription("Build hiring platform services");
        job.setLocation("Remote");
        job.setEmploymentType(EmploymentType.FULL_TIME);
        job.setSalaryMin(new BigDecimal("90000"));
        job.setSalaryMax(new BigDecimal("130000"));
        job.setSalaryCurrency("USD");
        job.getSkills().add("Spring Boot");
        job.setStatus(JobStatus.ACTIVE);
        job.setPostedAt(Instant.now());
        jobRepository.save(job);

        entityManager.flush();
        entityManager.clear();

        assertThat(jobRepository.findByCompanyId(company.getId())).hasSize(1);
        assertThat(jobRepository.findByStatus(JobStatus.ACTIVE)).isNotEmpty();
    }
}
