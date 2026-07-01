package com.hirelens.ai.summary;

public final class CandidateJobSummaryPromptTemplate {

    private CandidateJobSummaryPromptTemplate() {}

    public static String buildEvaluationPrompt(CandidateJobSummaryInput input) {
        return """
                Evaluate the candidate against the job opening and return structured JSON with fit score (0-100), score breakdown, strengths, and reviewable gaps.

                Candidate: %s %s
                Headline: %s
                Location: %s
                Skills: %s
                Experience summary: %s
                Resume excerpt: %s
                Enrichment skills: %s
                Enrichment domains: %s
                Seniority signal: %s

                Job title: %s
                Job location: %s
                Required skills: %s
                Job description: %s
                """
                .formatted(
                        input.firstName(),
                        input.lastName(),
                        nullToEmpty(input.headline()),
                        nullToEmpty(input.location()),
                        String.join(", ", input.candidateSkills()),
                        nullToEmpty(input.experienceSummary()),
                        truncate(input.resumeText(), 2000),
                        String.join(", ", input.enrichmentSkills()),
                        String.join(", ", input.enrichmentDomains()),
                        nullToEmpty(input.enrichmentSeniority()),
                        input.jobTitle(),
                        nullToEmpty(input.jobLocation()),
                        String.join(", ", input.jobSkills()),
                        truncate(input.jobDescription(), 3000));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return nullToEmpty(value);
        }
        return value.substring(0, maxLength);
    }
}
