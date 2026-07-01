package com.hirelens.ai.summary;

public final class ScoreNormalizer {

    private ScoreNormalizer() {}

    public static int normalize(double rawScore) {
        if (Double.isNaN(rawScore) || Double.isInfinite(rawScore)) {
            return 0;
        }
        return (int) Math.round(clamp(rawScore, 0.0, 100.0));
    }

    public static int weightedAverage(int... scores) {
        if (scores.length == 0) {
            return 0;
        }
        double total = 0;
        for (int score : scores) {
            total += clamp(score, 0, 100);
        }
        return normalize(total / scores.length);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
