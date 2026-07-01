package com.hirelens.search.index;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.embedding.model.CandidateProfileText;
import com.hirelens.search.embedding.model.EmbeddingResult;
import com.hirelens.search.exception.EmbeddingProcessingException;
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
class OpenSearchCandidateSearchIndexerConfig {

    @Bean
    @Primary
    public CandidateSearchIndexer openSearchCandidateSearchIndexer(
            RestClient openSearchRestClient,
            ObjectMapper objectMapper,
            SearchEmbeddingProperties properties) {
        return new RestClientCandidateSearchIndexer(
                openSearchRestClient, objectMapper, properties);
    }

    static class RestClientCandidateSearchIndexer implements CandidateSearchIndexer {

        private static final Logger log =
                LoggerFactory.getLogger(RestClientCandidateSearchIndexer.class);

        private final RestClient openSearchRestClient;
        private final ObjectMapper objectMapper;
        private final SearchEmbeddingProperties properties;

        RestClientCandidateSearchIndexer(
                RestClient openSearchRestClient,
                ObjectMapper objectMapper,
                SearchEmbeddingProperties properties) {
            this.openSearchRestClient = openSearchRestClient;
            this.objectMapper = objectMapper;
            this.properties = properties;
        }

        @Override
        public void indexCandidate(CandidateProfileText profileText, EmbeddingResult embeddingResult) {
            try {
                Map<String, Object> document =
                        LoggingCandidateSearchIndexer.buildDocument(profileText, embeddingResult);
                String index = properties.getCandidatesIndex();
                openSearchRestClient
                        .put()
                        .uri("/" + index + "/_doc/" + profileText.candidateId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(objectMapper.writeValueAsString(document))
                        .retrieve()
                        .toBodilessEntity();
                log.info(
                        "Indexed candidate {} into OpenSearch index {}",
                        profileText.candidateId(),
                        index);
            } catch (Exception ex) {
                throw new EmbeddingProcessingException(
                        "Failed to index candidate into OpenSearch", ex);
            }
        }
    }
}
