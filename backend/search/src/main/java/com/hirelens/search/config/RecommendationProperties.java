package com.hirelens.search.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hirelens.recommendations")
public class RecommendationProperties {

    private Weights weights = new Weights();
    private int defaultPageSize = 20;
    private int scoringPoolLimit = 500;
    private double searchBehaviourPlaceholderWeight = 0.0;

    public Weights getWeights() {
        return weights;
    }

    public void setWeights(Weights weights) {
        this.weights = weights;
    }

    public int getDefaultPageSize() {
        return defaultPageSize;
    }

    public void setDefaultPageSize(int defaultPageSize) {
        this.defaultPageSize = defaultPageSize;
    }

    public int getScoringPoolLimit() {
        return scoringPoolLimit;
    }

    public void setScoringPoolLimit(int scoringPoolLimit) {
        this.scoringPoolLimit = scoringPoolLimit;
    }

    public double getSearchBehaviourPlaceholderWeight() {
        return searchBehaviourPlaceholderWeight;
    }

    public void setSearchBehaviourPlaceholderWeight(double searchBehaviourPlaceholderWeight) {
        this.searchBehaviourPlaceholderWeight = searchBehaviourPlaceholderWeight;
    }

    public static class Weights {
        private double matching = 0.6;
        private double vector = 0.25;
        private double freshness = 0.1;
        private double completeness = 0.05;

        public double getMatching() {
            return matching;
        }

        public void setMatching(double matching) {
            this.matching = matching;
        }

        public double getVector() {
            return vector;
        }

        public void setVector(double vector) {
            this.vector = vector;
        }

        public double getFreshness() {
            return freshness;
        }

        public void setFreshness(double freshness) {
            this.freshness = freshness;
        }

        public double getCompleteness() {
            return completeness;
        }

        public void setCompleteness(double completeness) {
            this.completeness = completeness;
        }
    }
}
