package com.hirelens.search.matching.dto;

public record MatchBreakdown(
        int overallScore,
        String skillMatch,
        String experienceMatch,
        String seniorityMatch,
        String locationMatch) {

    public static MatchBreakdown fromOverallScore(int overallScore) {
        return new MatchBreakdown(overallScore, "pending", "pending", "pending", "pending");
    }
}
