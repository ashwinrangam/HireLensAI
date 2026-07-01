package com.hirelens.app.infrastructure.config;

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
public class CandidateSearchIndexInitializer {

    private static final Logger log = LoggerFactory.getLogger(CandidateSearchIndexInitializer.class);

    private final RestClient openSearchRestClient;
    private final SearchEmbeddingProperties embeddingProperties;

    public CandidateSearchIndexInitializer(
            RestClient openSearchRestClient, SearchEmbeddingProperties embeddingProperties) {
        this.openSearchRestClient = openSearchRestClient;
        this.embeddingProperties = embeddingProperties;
    }

    @PostConstruct
    public void ensureCandidateSearchIndex() {
        String index = embeddingProperties.getCandidatesIndex();
        int dimensions = embeddingProperties.getDimensions();
        try {
            openSearchRestClient.head().uri("/" + index).retrieve().toBodilessEntity();
            log.info("OpenSearch candidate index already exists: {}", index);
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
                              "candidateId": { "type": "long" },
                              "resumeId": { "type": "long" },
                              "headline": { "type": "text" },
                              "summary": { "type": "text" },
                              "skills": { "type": "keyword" },
                              "domains": { "type": "keyword" },
                              "seniority": { "type": "keyword" },
                              "sourceHash": { "type": "keyword" },
                              "modelName": { "type": "keyword" },
                              "vectorVersion": { "type": "keyword" },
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
                log.info("Created OpenSearch candidate index with vector mapping: {}", index);
            } catch (Exception ex) {
                log.warn(
                        "Could not create OpenSearch candidate index {} during startup: {}",
                        index,
                        ex.getMessage());
            }
        }
    }
}
