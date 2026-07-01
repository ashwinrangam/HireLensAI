package com.hirelens.search.index;

import com.hirelens.common.jobs.JobIndexingTrigger;
import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.repository.JobRepository;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.search.embedding.JobEmbeddingPipelineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobIndexingTriggerService implements JobIndexingTrigger {

    private final JobRepository jobRepository;
    private final JobSearchIndexer jobSearchIndexer;
    private final JobEmbeddingPipelineService jobEmbeddingPipelineService;

    public JobIndexingTriggerService(
            JobRepository jobRepository,
            JobSearchIndexer jobSearchIndexer,
            JobEmbeddingPipelineService jobEmbeddingPipelineService) {
        this.jobRepository = jobRepository;
        this.jobSearchIndexer = jobSearchIndexer;
        this.jobEmbeddingPipelineService = jobEmbeddingPipelineService;
    }

    @Override
    @Transactional
    public void onJobSaved(Long jobId) {
        Job job =
                jobRepository
                        .findById(jobId)
                        .orElseThrow(() -> new NotFoundException("Job not found: " + jobId));
        jobEmbeddingPipelineService.ensureEmbedding(job);
        jobSearchIndexer.indexJob(job);
    }
}
