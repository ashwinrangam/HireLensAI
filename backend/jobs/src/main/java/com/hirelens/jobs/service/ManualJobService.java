package com.hirelens.jobs.service;

import com.hirelens.jobs.dto.CreateManualJobRequest;
import com.hirelens.jobs.dto.JobResponse;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.ingestion.CreateManualJobCommand;
import com.hirelens.jobs.ingestion.JobIngestionPipelineService;
import com.hirelens.jobs.ingestion.JobNormalizationMapper;
import com.hirelens.jobs.ingestion.NormalizedJobRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManualJobService {

    private final JobNormalizationMapper normalizationMapper;
    private final JobIngestionPipelineService ingestionPipelineService;

    public ManualJobService(
            JobNormalizationMapper normalizationMapper,
            JobIngestionPipelineService ingestionPipelineService) {
        this.normalizationMapper = normalizationMapper;
        this.ingestionPipelineService = ingestionPipelineService;
    }

    @Transactional
    public JobResponse createManualJob(CreateManualJobRequest request) {
        NormalizedJobRecord record =
                normalizationMapper.toManualRecord(
                        new CreateManualJobCommand(
                                request.title(),
                                request.companyName(),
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
