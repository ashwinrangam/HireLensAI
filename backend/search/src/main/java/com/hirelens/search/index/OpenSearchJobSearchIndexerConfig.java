package com.hirelens.search.index;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.jobs.config.JobIngestionProperties;
import com.hirelens.jobs.entity.Job;
import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.entity.JobEmbedding;
import com.hirelens.search.exception.EmbeddingProcessingException;
import com.hirelens.search.repository.JobEmbeddingRepository;
import com.hirelens.search.util.EmbeddingVectorUtil;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
@ConditionalOnBean(RestClient.class)
class OpenSearchJobSearchIndexerConfig {

    @Bean
    @Primary
    public JobSearchIndexer openSearchJobSearchIndexer(
            RestClient openSearchRestClient,
            ObjectMapper objectMapper,
            JobIngestionProperties ingestionProperties,
            JobEmbeddingRepository jobEmbeddingRepository,
            SearchEmbeddingProperties embeddingProperties) {
        return new RestClientJobSearchIndexer(
                openSearchRestClient,
                objectMapper,
                ingestionProperties,
                jobEmbeddingRepository,
                embeddingProperties);
    }

    static class RestClientJobSearchIndexer implements JobSearchIndexer {

        private static final Logger log = LoggerFactory.getLogger(RestClientJobSearchIndexer.class);

        private final RestClient openSearchRestClient;
        private final ObjectMapper objectMapper;
        private final JobIngestionProperties ingestionProperties;
        private final JobEmbeddingRepository jobEmbeddingRepository;
        private final SearchEmbeddingProperties embeddingProperties;

        RestClientJobSearchIndexer(
                RestClient openSearchRestClient,
                ObjectMapper objectMapper,
                JobIngestionProperties ingestionProperties,
                JobEmbeddingRepository jobEmbeddingRepository,
                SearchEmbeddingProperties embeddingProperties) {
            this.openSearchRestClient = openSearchRestClient;
            this.objectMapper = objectMapper;
            this.ingestionProperties = ingestionProperties;
            this.jobEmbeddingRepository = jobEmbeddingRepository;
            this.embeddingProperties = embeddingProperties;
        }

        @Override
        public void indexJob(Job job) {
            try {
                Map<String, Object> document = buildDocument(job, jobEmbeddingRepository, embeddingProperties);
                String index = ingestionProperties.getJobsIndex();
                openSearchRestClient
                        .put()
                        .uri("/" + index + "/_doc/" + job.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(objectMapper.writeValueAsString(document))
                        .retrieve()
                        .toBodilessEntity();
                log.info("Indexed job {} into OpenSearch index {}", job.getId(), index);
            } catch (Exception ex) {
                throw new EmbeddingProcessingException("Failed to index job into OpenSearch", ex);
            }
        }
    }

    static Map<String, Object> buildDocument(
            Job job,
            JobEmbeddingRepository jobEmbeddingRepository,
            SearchEmbeddingProperties embeddingProperties) {
        Map<String, Object> document = new HashMap<>(LoggingJobSearchIndexer.buildDocument(job));
        jobEmbeddingRepository
                .findByJobId(job.getId())
                .ifPresent(
                        embedding -> {
                            if (embedding.getEmbeddingVector() != null
                                    && !embedding.getEmbeddingVector().isBlank()) {
                                document.put(
                                        "embedding",
                                        EmbeddingVectorUtil.deserialize(embedding.getEmbeddingVector()));
                                document.put("modelName", embedding.getModelName());
                                document.put("vectorVersion", embedding.getVectorVersion());
                            }
                        });
        if (!document.containsKey("modelName")) {
            document.put("modelName", embeddingProperties.getModelName());
            document.put("vectorVersion", embeddingProperties.getVectorVersion());
        }
        return document;
    }
}
