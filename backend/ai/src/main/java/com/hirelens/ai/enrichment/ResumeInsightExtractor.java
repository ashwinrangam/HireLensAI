package com.hirelens.ai.enrichment;

import com.hirelens.ai.dto.EnrichmentExtractionResponse;

public interface ResumeInsightExtractor {

    EnrichmentExtractionResponse extract(String resumeText);
}
