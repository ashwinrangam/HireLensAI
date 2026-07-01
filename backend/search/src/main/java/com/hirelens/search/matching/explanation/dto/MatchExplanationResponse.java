package com.hirelens.search.matching.explanation.dto;

import com.hirelens.search.matching.engine.dto.MatchScoreBreakdown;
import com.hirelens.search.matching.explanation.MatchExplanationAudience;
import java.util.List;

public record MatchExplanationResponse(
        int totalScore,
        MatchScoreBreakdown scoreBreakdown,
        MatchedFactors matchedFactors,
        MissingSkills missingSkills,
        List<ContributorItem> positiveContributors,
        List<ContributorItem> negativeContributors,
        String narrativeSummary,
        MatchExplanationAudience audience,
        boolean stale,
        String disclaimer) {}
