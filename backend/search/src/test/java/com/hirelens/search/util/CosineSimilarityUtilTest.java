package com.hirelens.search.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CosineSimilarityUtilTest {

    @Test
    void identicalVectorsProduceMaximumScore() {
        float[] vector = {0.6f, 0.8f};

        double cosine = CosineSimilarityUtil.cosineSimilarity(vector, vector);

        assertThat(cosine).isEqualTo(1.0);
        assertThat(CosineSimilarityUtil.normalizeToPercentage(cosine)).isEqualTo(100);
    }

    @Test
    void orthogonalVectorsProduceMidpointScore() {
        float[] left = {1f, 0f};
        float[] right = {0f, 1f};

        double cosine = CosineSimilarityUtil.cosineSimilarity(left, right);

        assertThat(cosine).isEqualTo(0.0);
        assertThat(CosineSimilarityUtil.normalizeToPercentage(cosine)).isEqualTo(50);
    }

    @Test
    void oppositeVectorsProduceMinimumScore() {
        float[] left = {1f, 0f};
        float[] right = {-1f, 0f};

        double cosine = CosineSimilarityUtil.cosineSimilarity(left, right);

        assertThat(cosine).isEqualTo(-1.0);
        assertThat(CosineSimilarityUtil.normalizeToPercentage(cosine)).isEqualTo(0);
    }

    @Test
    void mismatchedDimensionsReturnZeroSimilarity() {
        float[] left = {1f, 0f};
        float[] right = {1f};

        assertThat(CosineSimilarityUtil.cosineSimilarity(left, right)).isEqualTo(0.0);
        assertThat(CosineSimilarityUtil.normalizeToPercentage(0.0)).isEqualTo(50);
    }
}
