package com.hirelens.jobs.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hirelens.common.exception.NotFoundException;
import com.hirelens.employer.entity.Company;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.UpdateJobRequest;
import com.hirelens.jobs.entity.EmploymentType;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.jobs.repository.JobRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployerWorkspaceJobServiceTest {

    @Mock private EmployerContextService employerContextService;
    @Mock private EmployerJobService employerJobService;
    @Mock private JobRepository jobRepository;

    @InjectMocks private EmployerWorkspaceJobService workspaceJobService;

    @Test
    void closeJobSetsStatusClosed() {
        Employer employer = employerWithId(10L);
        Job job = ownedJob(5L, employer.getId());
        when(employerContextService.requireActiveEmployerProfile()).thenReturn(employer);
        when(jobRepository.findByIdAndEmployerId(5L, 10L)).thenReturn(Optional.of(job));
        when(jobRepository.save(job)).thenReturn(job);

        var response = workspaceJobService.closeJob(5L);

        assertThat(response.status()).isEqualTo(JobStatus.CLOSED);
        assertThat(job.getStatus()).isEqualTo(JobStatus.CLOSED);
        verify(jobRepository).save(job);
    }

    @Test
    void getJobRejectsForeignEmployerJob() {
        Employer employer = employerWithId(10L);
        when(employerContextService.requireActiveEmployerProfile()).thenReturn(employer);
        when(jobRepository.findByIdAndEmployerId(99L, 10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workspaceJobService.getJob(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Job not found");
    }

    @Test
    void updateJobAppliesRequestFields() {
        Employer employer = employerWithId(10L);
        Job job = ownedJob(5L, employer.getId());
        when(employerContextService.requireActiveEmployerProfile()).thenReturn(employer);
        when(jobRepository.findByIdAndEmployerId(5L, 10L)).thenReturn(Optional.of(job));
        when(jobRepository.save(job)).thenReturn(job);

        UpdateJobRequest request =
                new UpdateJobRequest(
                        "Senior Engineer",
                        "Remote",
                        "Build APIs",
                        null,
                        null,
                        "USD",
                        List.of("Java"),
                        EmploymentType.FULL_TIME,
                        RemoteStatus.REMOTE,
                        "https://example.com/apply",
                        JobStatus.ACTIVE);

        var response = workspaceJobService.updateJob(5L, request);

        assertThat(response.title()).isEqualTo("Senior Engineer");
        assertThat(response.status()).isEqualTo(JobStatus.ACTIVE);
        assertThat(job.getPostedAt()).isNotNull();
    }

    private Employer employerWithId(long id) {
        Company company = new Company();
        company.setId(1L);
        company.setName("Acme");
        Employer employer = new Employer();
        employer.setId(id);
        employer.setCompany(company);
        return employer;
    }

    private Job ownedJob(long jobId, long employerId) {
        Job job = new Job();
        job.setId(jobId);
        job.setEmployerId(employerId);
        job.setTitle("Engineer");
        job.setSourceType(JobSourceType.EMPLOYER);
        job.setStatus(JobStatus.DRAFT);
        job.setCompany(employerWithId(employerId).getCompany());
        return job;
    }
}
