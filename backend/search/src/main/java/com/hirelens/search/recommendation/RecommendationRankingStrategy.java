package com.hirelens.search.recommendation;

import com.hirelens.search.config.RecommendationProperties;
import org.springframework.stereotype.Component;

@Component
public class RecommendationRankingStrategy {

    public record ScoreInputs(
            double matchingScore,
            double vectorScore,
            double freshnessScore,
            double completenessScore) {}

    public double compositeScore(ScoreInputs inputs, RecommendationProperties.Weights weights) {
        double matching = normalizePercent(inputs.matchingScore());
        double vector = normalizePercent(inputs.vectorScore());
        double freshness = clamp(inputs.freshnessScore());
        double completeness = normalizePercent(inputs.completenessScore());

        return (weights.getMatching() * matching)
                + (weights.getVector() * vector)
                + (weights.getFreshness() * freshness)
                + (weights.getCompleteness() * completeness);
    }

    public int compositeScorePercent(ScoreInputs inputs, RecommendationProperties.Weights weights) {
        return (int) Math.round(compositeScore(inputs, weights) * 100.0);
    }

    private double normalizePercent(double value) {
        return clamp(value / 100.0);
    }

    private double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
