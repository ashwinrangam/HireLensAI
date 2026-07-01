package com.hirelens.jobs.ingestion;

import com.hirelens.common.jobs.JobIndexingTrigger;
import com.hirelens.employer.entity.Company;
import com.hirelens.employer.repository.CompanyRepository;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobIngestionRun;
import com.hirelens.jobs.entity.JobIngestionRunStatus;
import com.hirelens.jobs.entity.JobSourceType;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.jobs.repository.JobIngestionRunRepository;
import com.hirelens.jobs.repository.JobRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobIngestionPipelineService {

    private static final Logger log = LoggerFactory.getLogger(JobIngestionPipelineService.class);

    private final JobRepository jobRepository;
    private final JobIngestionRunRepository ingestionRunRepository;
    private final CompanyRepository companyRepository;
    private final JobNormalizationMapper normalizationMapper;
    private final JobDeduplicationService deduplicationService;
    private final JobIngestionValidator validator;
    private final JobIngestionMetrics metrics;
    private final ObjectProvider<JobIndexingTrigger> indexingTriggerProvider;

    public JobIngestionPipelineService(
            JobRepository jobRepository,
            JobIngestionRunRepository ingestionRunRepository,
            CompanyRepository companyRepository,
            JobNormalizationMapper normalizationMapper,
            JobDeduplicationService deduplicationService,
            JobIngestionValidator validator,
            JobIngestionMetrics metrics,
            ObjectProvider<JobIndexingTrigger> indexingTriggerProvider) {
        this.jobRepository = jobRepository;
        this.ingestionRunRepository = ingestionRunRepository;
        this.companyRepository = companyRepository;
        this.normalizationMapper = normalizationMapper;
        this.deduplicationService = deduplicationService;
        this.validator = validator;
        this.metrics = metrics;
        this.indexingTriggerProvider = indexingTriggerProvider;
    }

    @Transactional
    public JobIngestionRun ingestJobs(JobSourceType sourceType, List<NormalizedJobRecord> records) {
        long startedAt = System.nanoTime();
        JobIngestionRun run = startRun(sourceType);
        List<String> failures = new ArrayList<>();

        try {
            run.setFetchedCount(records.size());
            for (NormalizedJobRecord record : records) {
                try {
                    IngestionResult result = ingestSingle(record);
                    switch (result.outcome()) {
                        case CREATED -> run.setCreatedCount(run.getCreatedCount() + 1);
                        case UPDATED -> run.setUpdatedCount(run.getUpdatedCount() + 1);
                        case SKIPPED -> run.setSkippedCount(run.getSkippedCount() + 1);
                    }
                } catch (Exception ex) {
                    run.setFailedCount(run.getFailedCount() + 1);
                    String reason =
                            "source="
                                    + record.sourceType()
                                    + " externalId="
                                    + record.externalSourceId()
                                    + " reason="
                                    + ex.getMessage();
                    failures.add(reason);
                    log.warn("Job ingestion failed for {}: {}", record.externalSourceId(), ex.getMessage(), ex);
                }
            }

            run.setStatus(JobIngestionRunStatus.COMPLETED);
            if (!failures.isEmpty()) {
                run.setErrorSummary(String.join("; ", failures.subList(0, Math.min(failures.size(), 5))));
            }
            metrics.recordSuccess(System.nanoTime() - startedAt);
            log.info(
                    "Job ingestion completed source={} fetched={} created={} updated={} skipped={} failed={}",
                    sourceType,
                    run.getFetchedCount(),
                    run.getCreatedCount(),
                    run.getUpdatedCount(),
                    run.getSkippedCount(),
                    run.getFailedCount());
        } catch (Exception ex) {
            run.setStatus(JobIngestionRunStatus.FAILED);
            run.setErrorSummary(ex.getMessage());
            metrics.recordFailure(System.nanoTime() - startedAt);
            log.error("Job ingestion run failed source={}: {}", sourceType, ex.getMessage(), ex);
        } finally {
            run.setCompletedAt(Instant.now());
            ingestionRunRepository.save(run);
        }

        return run;
    }

    @Transactional
    public Job persistJob(NormalizedJobRecord record) {
        return ingestSingle(record).job();
    }

    private IngestionResult ingestSingle(NormalizedJobRecord record) {
        validator.validate(record);
        Company company = normalizationMapper.resolveCompany(record, companyRepository);
        Optional<Job> existing = deduplicationService.findExistingJob(record, company.getId());

        if (existing.isPresent()) {
            Job job = existing.get();
            if (deduplicationService.isUnchanged(job, record, company.getId())) {
                return new IngestionResult(IngestionOutcome.SKIPPED, job);
            }
            normalizationMapper.applyToEntity(job, record, company);
            Job saved = jobRepository.save(job);
            triggerIndexing(saved);
            return new IngestionResult(IngestionOutcome.UPDATED, saved);
        }

        Job job = new Job();
        normalizationMapper.applyToEntity(job, record, company);
        Job saved = jobRepository.save(job);
        triggerIndexing(saved);
        return new IngestionResult(IngestionOutcome.CREATED, saved);
    }

    private JobIngestionRun startRun(JobSourceType sourceType) {
        JobIngestionRun run = new JobIngestionRun();
        run.setSourceType(sourceType);
        run.setStatus(JobIngestionRunStatus.RUNNING);
        run.setStartedAt(Instant.now());
        return ingestionRunRepository.saveAndFlush(run);
    }

    private void triggerIndexing(Job job) {
        if (job.getStatus() != JobStatus.ACTIVE) {
            return;
        }
        indexingTriggerProvider.ifAvailable(
                trigger -> {
                    try {
                        trigger.onJobSaved(job.getId());
                    } catch (Exception ex) {
                        log.warn(
                                "Failed to trigger job indexing for job {}: {}",
                                job.getId(),
                                ex.getMessage(),
                                ex);
                    }
                });
    }

    private enum IngestionOutcome {
        CREATED,
        UPDATED,
        SKIPPED
    }

    private record IngestionResult(IngestionOutcome outcome, Job job) {}
}
