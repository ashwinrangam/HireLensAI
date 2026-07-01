package com.hirelens.search.index;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.embedding.model.CandidateProfileText;
import com.hirelens.search.embedding.model.EmbeddingResult;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LoggingCandidateSearchIndexer implements CandidateSearchIndexer {

    private static final Logger log = LoggerFactory.getLogger(LoggingCandidateSearchIndexer.class);

    private final ObjectMapper objectMapper;
    private final SearchEmbeddingProperties properties;

    public LoggingCandidateSearchIndexer(
            ObjectMapper objectMapper, SearchEmbeddingProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @Override
    public void indexCandidate(CandidateProfileText profileText, EmbeddingResult embeddingResult) {
        try {
            Map<String, Object> document = buildDocument(profileText, embeddingResult);
            log.info(
                    "Indexed candidate {} into search index {} (log fallback): {}",
                    profileText.candidateId(),
                    properties.getCandidatesIndex(),
                    objectMapper.writeValueAsString(document));
        } catch (Exception ex) {
            throw new com.hirelens.search.exception.EmbeddingProcessingException(
                    "Failed to log candidate search index document", ex);
        }
    }

    static Map<String, Object> buildDocument(
            CandidateProfileText profileText, EmbeddingResult embeddingResult) {
        Map<String, Object> document = new HashMap<>();
        document.put("candidateId", profileText.candidateId());
        document.put("resumeId", profileText.resumeId());
        document.put("headline", profileText.headline());
        document.put("summary", profileText.summary());
        document.put("skills", profileText.skills());
        document.put("domains", profileText.domains());
        document.put("seniority", profileText.seniority());
        document.put("sourceHash", profileText.sourceHash());
        document.put("modelName", embeddingResult.modelName());
        document.put("vectorVersion", embeddingResult.vectorVersion());
        document.put("embedding", embeddingResult.vector());
        return document;
    }
}
