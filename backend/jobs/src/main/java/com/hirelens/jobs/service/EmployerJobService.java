package com.hirelens.jobs.service;

import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.jobs.dto.CreateEmployerJobRequest;
import com.hirelens.jobs.dto.JobResponse;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.ingestion.CreateEmployerJobCommand;
import com.hirelens.jobs.ingestion.JobIngestionPipelineService;
import com.hirelens.jobs.ingestion.JobNormalizationMapper;
import com.hirelens.jobs.ingestion.NormalizedJobRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployerJobService {

    private final EmployerContextService employerContextService;
    private final JobNormalizationMapper normalizationMapper;
    private final JobIngestionPipelineService ingestionPipelineService;

    public EmployerJobService(
            EmployerContextService employerContextService,
            JobNormalizationMapper normalizationMapper,
            JobIngestionPipelineService ingestionPipelineService) {
        this.employerContextService = employerContextService;
        this.normalizationMapper = normalizationMapper;
        this.ingestionPipelineService = ingestionPipelineService;
    }

    @Transactional
    public JobResponse createJob(CreateEmployerJobRequest request) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        NormalizedJobRecord record =
                normalizationMapper.toEmployerRecord(
                        employer.getCompany().getId(),
                        employer.getId(),
                        employer.getCompany().getName(),
                        new CreateEmployerJobCommand(
                                request.title(),
                                request.location(),
                                request.description(),
                                request.salaryMin(),
                                request.salaryMax(),
                                request.salaryCurrency(),
                                request.skills(),
                                request.employmentType(),
                                request.remoteStatus(),
                                request.applyUrl(),
                                request.status(),
                                request.externalSourceId()));
        Job saved = ingestionPipelineService.persistJob(record);
        return JobResponse.from(saved);
    }
}
