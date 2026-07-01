package com.hirelens.search.embedding;

import com.hirelens.jobs.entity.Job;
import com.hirelens.jobs.entity.JobStatus;
import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.embedding.model.EmbeddingResult;
import com.hirelens.search.embedding.model.JobProfileText;
import com.hirelens.search.entity.JobEmbedding;
import com.hirelens.search.repository.JobEmbeddingRepository;
import com.hirelens.search.util.EmbeddingVectorUtil;
import java.time.Instant;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobEmbeddingPipelineService {

    private static final Logger log = LoggerFactory.getLogger(JobEmbeddingPipelineService.class);

    private final SearchEmbeddingProperties properties;
    private final JobProfileTextBuilder profileTextBuilder;
    private final EmbeddingProvider embeddingProvider;
    private final JobEmbeddingRepository embeddingRepository;

    public JobEmbeddingPipelineService(
            SearchEmbeddingProperties properties,
            JobProfileTextBuilder profileTextBuilder,
            EmbeddingProvider embeddingProvider,
            JobEmbeddingRepository embeddingRepository) {
        this.properties = properties;
        this.profileTextBuilder = profileTextBuilder;
        this.embeddingProvider = embeddingProvider;
        this.embeddingRepository = embeddingRepository;
    }

    @Transactional
    public void ensureEmbedding(Job job) {
        if (!properties.isEnabled() || job.getStatus() != JobStatus.ACTIVE) {
            return;
        }

        JobProfileText profileText = profileTextBuilder.build(job);
        JobEmbedding existing = embeddingRepository.findByJobId(job.getId()).orElse(null);
        if (existing != null && Objects.equals(existing.getSourceHash(), profileText.sourceHash())) {
            log.debug("Job embedding skipped jobId={} unchanged sourceHash", job.getId());
            return;
        }

        EmbeddingResult embeddingResult = embeddingProvider.generateEmbedding(profileText.fullText());
        JobEmbedding embedding = existing != null ? existing : new JobEmbedding();
        embedding.setJobId(job.getId());
        embedding.setModelName(embeddingResult.modelName());
        embedding.setVectorVersion(embeddingResult.vectorVersion());
        embedding.setSourceHash(profileText.sourceHash());
        embedding.setDimensions(embeddingResult.dimensions());
        embedding.setEmbeddingVector(EmbeddingVectorUtil.serialize(embeddingResult.vector()));
        embedding.setGeneratedAt(Instant.now());
        embeddingRepository.save(embedding);

        log.info("Job embedding generated jobId={} dimensions={}", job.getId(), embedding.getDimensions());
    }
}
