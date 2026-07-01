package com.hirelens.search.recommendation;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.search.config.RecommendationProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RecommendationRankingStrategyTest {

    private RecommendationRankingStrategy strategy;
    private RecommendationProperties.Weights weights;

    @BeforeEach
    void setUp() {
        strategy = new RecommendationRankingStrategy();
        weights = new RecommendationProperties.Weights();
        weights.setMatching(0.6);
        weights.setVector(0.25);
        weights.setFreshness(0.1);
        weights.setCompleteness(0.05);
    }

    @Test
    void ranksHigherCompositeWhenMatchingAndVectorAreStrong() {
        var strong =
                new RecommendationRankingStrategy.ScoreInputs(90, 85, 80, 70);
        var weak = new RecommendationRankingStrategy.ScoreInputs(40, 30, 50, 40);

        assertThat(strategy.compositeScorePercent(strong, weights))
                .isGreaterThan(strategy.compositeScorePercent(weak, weights));
    }

    @Test
    void compositeScoreUsesConfiguredWeights() {
        var inputs = new RecommendationRankingStrategy.ScoreInputs(100, 100, 100, 100);

        assertThat(strategy.compositeScorePercent(inputs, weights)).isEqualTo(100);
    }

    @Test
    void freshnessAndCompletenessBoostCompositeScore() {
        var freshComplete =
                new RecommendationRankingStrategy.ScoreInputs(70, 60, 100, 100);
        var staleIncomplete =
                new RecommendationRankingStrategy.ScoreInputs(70, 60, 20, 20);

        assertThat(strategy.compositeScorePercent(freshComplete, weights))
                .isGreaterThan(strategy.compositeScorePercent(staleIncomplete, weights));
    }

    @Test
    void compositeScoreIsBoundedBetweenZeroAndOneHundred() {
        var zero = new RecommendationRankingStrategy.ScoreInputs(0, 0, 0, 0);
        var max = new RecommendationRankingStrategy.ScoreInputs(100, 100, 100, 100);

        assertThat(strategy.compositeScorePercent(zero, weights)).isZero();
        assertThat(strategy.compositeScorePercent(max, weights)).isEqualTo(100);
    }
}
