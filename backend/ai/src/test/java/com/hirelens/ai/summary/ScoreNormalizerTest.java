package com.hirelens.ai.summary;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ScoreNormalizerTest {

    @Test
    void clampsAndRoundsScoresToZeroThroughOneHundred() {
        assertThat(ScoreNormalizer.normalize(-12.4)).isZero();
        assertThat(ScoreNormalizer.normalize(0.0)).isZero();
        assertThat(ScoreNormalizer.normalize(72.4)).isEqualTo(72);
        assertThat(ScoreNormalizer.normalize(72.6)).isEqualTo(73);
        assertThat(ScoreNormalizer.normalize(150.0)).isEqualTo(100);
        assertThat(ScoreNormalizer.normalize(Double.NaN)).isZero();
    }

    @Test
    void weightedAverageNormalizesComponentScores() {
        assertThat(ScoreNormalizer.weightedAverage(100, 100, 100, 100, 100)).isEqualTo(100);
        assertThat(ScoreNormalizer.weightedAverage(0, 50, 100)).isEqualTo(50);
        assertThat(ScoreNormalizer.weightedAverage(120, -10, 40)).isEqualTo(47);
        assertThat(ScoreNormalizer.weightedAverage()).isZero();
    }
}
