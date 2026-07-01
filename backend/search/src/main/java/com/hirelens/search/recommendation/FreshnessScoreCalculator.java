package com.hirelens.search.recommendation;

import java.time.Duration;
import java.time.Instant;

public final class FreshnessScoreCalculator {

    private static final Duration STALE_PROFILE_THRESHOLD = Duration.ofDays(90);
    private static final Duration RECENT_JOB_THRESHOLD = Duration.ofDays(30);

    private FreshnessScoreCalculator() {}

    public static double jobFreshnessScore(Instant postedAt, Instant now) {
        if (postedAt == null) {
            return 0.5;
        }
        Duration age = Duration.between(postedAt, now);
        if (age.isNegative()) {
            return 1.0;
        }
        if (age.compareTo(RECENT_JOB_THRESHOLD) <= 0) {
            return 1.0;
        }
        long days = age.toDays();
        return Math.max(0.2, 1.0 - ((double) days / 180.0));
    }

    public static double profileFreshnessScore(Instant updatedAt, Instant now) {
        if (updatedAt == null) {
            return 0.4;
        }
        Duration age = Duration.between(updatedAt, now);
        if (age.isNegative()) {
            return 1.0;
        }
        if (age.compareTo(STALE_PROFILE_THRESHOLD) <= 0) {
            return 1.0;
        }
        long days = age.toDays();
        return Math.max(0.1, 1.0 - ((double) days / 365.0));
    }
}
