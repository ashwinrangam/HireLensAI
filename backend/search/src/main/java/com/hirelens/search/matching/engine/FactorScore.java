package com.hirelens.search.matching.engine;

public record FactorScore(String factor, double rawScore, String detail) {

    public FactorScore {
        rawScore = Math.max(0.0, Math.min(1.0, rawScore));
    }

    public int asPercentage() {
        return (int) Math.round(rawScore * 100.0);
    }
}
