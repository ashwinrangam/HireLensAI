package com.hirelens.search.embedding.model;

import java.util.List;

public record CandidateProfileText(
        Long candidateId,
        Long resumeId,
        Long enrichmentId,
        String fullText,
        String sourceHash,
        String headline,
        List<String> skills,
        List<String> domains,
        String seniority,
        String summary) {}
