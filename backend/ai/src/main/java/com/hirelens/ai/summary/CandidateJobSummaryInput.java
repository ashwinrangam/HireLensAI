package com.hirelens.ai.summary;

import java.util.List;

public record CandidateJobSummaryInput(
        Long candidateId,
        String firstName,
        String lastName,
        String headline,
        String location,
        String experienceSummary,
        List<String> candidateSkills,
        String resumeText,
        Long enrichmentId,
        List<String> enrichmentSkills,
        List<String> enrichmentDomains,
        String enrichmentSeniority,
        List<String> enrichmentExperienceTitles,
        String jobTitle,
        String jobDescription,
        String jobLocation,
        List<String> jobSkills) {}
