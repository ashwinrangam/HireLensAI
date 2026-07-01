package com.hirelens.jobs.service;

import com.hirelens.jobs.dto.JobDto;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobsService {

    private final JobRepository repository;

    public JobsService(JobRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public JobDto getById(Long id) {
        return repository.findById(id).map(this::toDto).orElse(null);
    }

    private JobDto toDto(Job job) {
        return new JobDto(
                job.getId(),
                job.getCompany().getId(),
                job.getTitle(),
                job.getDescription(),
                job.getLocation(),
                job.getEmploymentType(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getSalaryCurrency(),
                job.getSkills(),
                job.getStatus(),
                job.getPostedAt());
    }
}
