package com.hirelens.jobs.service;

import com.hirelens.common.exception.NotFoundException;
import com.hirelens.common.model.PagedResponse;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.CreateEmployerJobRequest;
import com.hirelens.jobs.dto.EmployerJobListResponse;
import com.hirelens.jobs.dto.JobResponse;
import com.hirelens.jobs.dto.UpdateJobRequest;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.repository.JobRepository;
import java.time.Instant;
import java.util.ArrayList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployerWorkspaceJobService {

    private final EmployerContextService employerContextService;
    private final EmployerJobService employerJobService;
    private final JobRepository jobRepository;

    public EmployerWorkspaceJobService(
            EmployerContextService employerContextService,
            EmployerJobService employerJobService,
            JobRepository jobRepository) {
        this.employerContextService = employerContextService;
        this.employerJobService = employerJobService;
        this.jobRepository = jobRepository;
    }

    @Transactional
    public JobResponse createJob(CreateEmployerJobRequest request) {
        return employerJobService.createJob(request);
    }

    @Transactional(readOnly = true)
    public EmployerJobListResponse listJobs(JobStatus status, int page, int size) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        Pageable pageable =
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Job> jobPage =
                status != null
                        ? jobRepository.findByEmployerIdAndStatus(
                                employer.getId(), status, pageable)
                        : jobRepository.findByEmployerId(employer.getId(), pageable);
        Page<JobResponse> mapped = jobPage.map(JobResponse::from);
        return new EmployerJobListResponse(PagedResponse.from(mapped), status);
    }

    @Transactional(readOnly = true)
    public JobResponse getJob(Long jobId) {
        Job job = requireOwnedJob(jobId);
        return JobResponse.from(job);
    }

    @Transactional
    public JobResponse updateJob(Long jobId, UpdateJobRequest request) {
        Job job = requireOwnedJob(jobId);
        job.setTitle(request.title().trim());
        job.setLocation(request.location());
        job.setDescription(request.description());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setSalaryCurrency(request.salaryCurrency());
        job.setEmploymentType(request.employmentType());
        job.setRemoteStatus(request.remoteStatus());
        job.setApplyUrl(request.applyUrl());
        if (request.skills() != null) {
            job.setSkills(new ArrayList<>(request.skills()));
        }
        if (request.status() != null) {
            job.setStatus(request.status());
            if (request.status() == JobStatus.ACTIVE && job.getPostedAt() == null) {
                job.setPostedAt(Instant.now());
            }
        }
        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public JobResponse closeJob(Long jobId) {
        Job job = requireOwnedJob(jobId);
        job.setStatus(JobStatus.CLOSED);
        return JobResponse.from(jobRepository.save(job));
    }

    private Job requireOwnedJob(Long jobId) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        return jobRepository
                .findByIdAndEmployerId(jobId, employer.getId())
                .orElseThrow(() -> new NotFoundException("Job not found"));
    }
}
