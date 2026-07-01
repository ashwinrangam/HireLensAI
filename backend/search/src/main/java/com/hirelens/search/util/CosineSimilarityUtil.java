package com.hirelens.search.util;

public final class CosineSimilarityUtil {

    private CosineSimilarityUtil() {}

    public static double cosineSimilarity(float[] left, float[] right) {
        if (left.length == 0 || right.length == 0 || left.length != right.length) {
            return 0.0;
        }
        double dot = 0.0;
        double leftNorm = 0.0;
        double rightNorm = 0.0;
        for (int i = 0; i < left.length; i++) {
            dot += left[i] * right[i];
            leftNorm += left[i] * left[i];
            rightNorm += right[i] * right[i];
        }
        if (leftNorm == 0.0 || rightNorm == 0.0) {
            return 0.0;
        }
        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    /** Maps cosine similarity in [-1, 1] to an integer percentage in [0, 100]. */
    public static int normalizeToPercentage(double cosineSimilarity) {
        double normalized = (cosineSimilarity + 1.0) / 2.0;
        double clamped = Math.max(0.0, Math.min(1.0, normalized));
        return (int) Math.round(clamped * 100.0);
    }
}
