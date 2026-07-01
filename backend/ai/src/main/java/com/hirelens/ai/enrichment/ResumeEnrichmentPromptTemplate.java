package com.hirelens.ai.enrichment;

public final class ResumeEnrichmentPromptTemplate {

    private ResumeEnrichmentPromptTemplate() {}

    public static String buildExtractionPrompt(String resumeText) {
        return """
                You are a resume analysis assistant. Extract structured insights from the resume text below.
                Return ONLY valid JSON matching this schema:
                {
                  "skills": [{"name": "string", "type": "TECHNICAL|SOFT", "confidence": 0.0-1.0}],
                  "experiences": [{
                    "company": "string|null",
                    "title": "string|null",
                    "startDate": "string|null",
                    "endDate": "string|null",
                    "summary": "string|null",
                    "unclearFields": ["field names that could not be determined"]
                  }],
                  "titles": [{"title": "string", "roleCategory": "string|null", "current": true|false}],
                  "domains": [{"domain": "healthcare|retail|fintech|ai|cloud|ecommerce|logistics|qsr|other", "confidence": 0.0-1.0}],
                  "seniority": {"level": "ENTRY|JUNIOR|MID|SENIOR|LEAD|MANAGER|ARCHITECT|PRINCIPAL|EXECUTIVE", "confidence": 0.0-1.0}
                }
                Normalize skill names, deduplicate entries, and flag unclear experience fields explicitly.

                Resume text:
                ---
                %s
                ---
                """
                .formatted(resumeText);
    }
}
