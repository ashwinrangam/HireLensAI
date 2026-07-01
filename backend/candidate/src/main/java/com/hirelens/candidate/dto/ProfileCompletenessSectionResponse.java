package com.hirelens.candidate.dto;

public record ProfileCompletenessSectionResponse(
        String section,
        String label,
        int weight,
        boolean complete,
        int earnedPoints,
        String missingHint) {}
