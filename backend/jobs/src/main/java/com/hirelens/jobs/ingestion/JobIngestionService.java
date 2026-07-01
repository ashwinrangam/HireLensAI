package com.hirelens.jobs.ingestion;

import com.hirelens.jobs.entity.JobIngestionRun;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.repository.JobIngestionRunRepository;
import com.hirelens.common.exception.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobIngestionService {

    private final List<JobExternalSource> externalSources;
    private final JobIngestionPipelineService pipelineService;
    private final JobIngestionRunRepository ingestionRunRepository;

    public JobIngestionService(
            List<JobExternalSource> externalSources,
            JobIngestionPipelineService pipelineService,
            JobIngestionRunRepository ingestionRunRepository) {
        this.externalSources = externalSources;
        this.pipelineService = pipelineService;
        this.ingestionRunRepository = ingestionRunRepository;
    }

    @Transactional
    public JobIngestionRun triggerAdzunaIngestion() {
        JobExternalSource source =
                externalSources.stream()
                        .filter(item -> item.sourceType() == JobSourceType.ADZUNA)
                        .findFirst()
                        .orElseThrow(
                                () ->
                                        new NotFoundException(
                                                "Adzuna job source adapter is not configured"));
        return pipelineService.ingestJobs(JobSourceType.ADZUNA, source.fetchJobs());
    }

    @Transactional(readOnly = true)
    public JobIngestionRun getIngestionRun(Long runId) {
        return ingestionRunRepository
                .findById(runId)
                .orElseThrow(() -> new NotFoundException("Ingestion run not found: " + runId));
    }
}
