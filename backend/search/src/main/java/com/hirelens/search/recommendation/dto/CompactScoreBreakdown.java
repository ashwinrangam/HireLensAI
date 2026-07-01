package com.hirelens.search.recommendation.dto;

import com.hirelens.search.matching.engine.dto.MatchScoreBreakdown;

public record CompactScoreBreakdown(
        int matching,
        Integer vector,
        int freshness,
        int completeness) {

    public static CompactScoreBreakdown from(
            int matchingScore,
            Integer vectorScore,
            int freshnessScore,
            int completenessScore) {
        return new CompactScoreBreakdown(
                matchingScore, vectorScore, freshnessScore, completenessScore);
    }

    public static CompactScoreBreakdown fromMatchBreakdown(
            MatchScoreBreakdown breakdown, int freshnessScore, int completenessScore) {
        int matchingTotal =
                breakdown.skills()
                        + breakdown.experience()
                        + breakdown.domain()
                        + breakdown.location()
                        + breakdown.salary();
        return new CompactScoreBreakdown(
                matchingTotal, breakdown.vector(), freshnessScore, completenessScore);
    }
}
