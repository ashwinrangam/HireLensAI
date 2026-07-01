package com.hirelens.ai.enrichment;

import com.hirelens.ai.dto.EnrichmentExtractionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AiEnrichmentClient {

    private static final Logger log = LoggerFactory.getLogger(AiEnrichmentClient.class);

    private final ResumeInsightExtractor insightExtractor;
    private final EnrichmentResponseValidator responseValidator;

    public AiEnrichmentClient(
            ResumeInsightExtractor insightExtractor,
            EnrichmentResponseValidator responseValidator) {
        this.insightExtractor = insightExtractor;
        this.responseValidator = responseValidator;
    }

    public EnrichmentExtractionResponse extractInsights(String resumeText) {
        String prompt = ResumeEnrichmentPromptTemplate.buildExtractionPrompt(resumeText);
        log.debug("Generated enrichment prompt with {} characters", prompt.length());

        EnrichmentExtractionResponse response = insightExtractor.extract(resumeText);
        return responseValidator.validate(response);
    }
}
