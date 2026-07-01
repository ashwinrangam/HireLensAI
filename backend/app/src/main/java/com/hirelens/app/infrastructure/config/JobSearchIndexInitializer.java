package com.hirelens.app.infrastructure.config;

import com.hirelens.jobs.config.JobIngestionProperties;
import com.hirelens.search.config.SearchEmbeddingProperties;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Profile("docker")
public class JobSearchIndexInitializer {

    private static final Logger log = LoggerFactory.getLogger(JobSearchIndexInitializer.class);

    private final RestClient openSearchRestClient;
    private final JobIngestionProperties ingestionProperties;
    private final SearchEmbeddingProperties embeddingProperties;

    public JobSearchIndexInitializer(
            RestClient openSearchRestClient,
            JobIngestionProperties ingestionProperties,
            SearchEmbeddingProperties embeddingProperties) {
        this.openSearchRestClient = openSearchRestClient;
        this.ingestionProperties = ingestionProperties;
        this.embeddingProperties = embeddingProperties;
    }

    @PostConstruct
    public void ensureJobSearchIndex() {
        String index = ingestionProperties.getJobsIndex();
        int dimensions = embeddingProperties.getDimensions();
        try {
            openSearchRestClient.head().uri("/" + index).retrieve().toBodilessEntity();
            log.info("OpenSearch job index already exists: {}", index);
        } catch (Exception notFound) {
            try {
                String mapping =
                        """
                        {
                          "settings": {
                            "index": {
                              "knn": true
                            }
                          },
                          "mappings": {
                            "properties": {
                              "jobId": { "type": "long" },
                              "title": { "type": "text" },
                              "companyName": { "type": "text" },
                              "location": { "type": "text" },
                              "description": { "type": "text" },
                              "skills": { "type": "keyword" },
                              "employmentType": { "type": "keyword" },
                              "remoteStatus": { "type": "keyword" },
                              "sourceType": { "type": "keyword" },
                              "status": { "type": "keyword" },
                              "salaryMin": { "type": "double" },
                              "salaryMax": { "type": "double" },
                              "postedAt": { "type": "date" },
                              "embedding": {
                                "type": "knn_vector",
                                "dimension": %d,
                                "method": {
                                  "name": "hnsw",
                                  "space_type": "cosinesimil",
                                  "engine": "nmslib"
                                }
                              }
                            }
                          }
                        }
                        """
                                .formatted(dimensions);
                openSearchRestClient
                        .put()
                        .uri("/" + index)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(mapping)
                        .retrieve()
                        .toBodilessEntity();
                log.info("Created OpenSearch job index with vector mapping: {}", index);
            } catch (Exception ex) {
                log.warn(
                        "Could not create OpenSearch job index {} during startup: {}",
                        index,
                        ex.getMessage());
            }
        }
    }
}
