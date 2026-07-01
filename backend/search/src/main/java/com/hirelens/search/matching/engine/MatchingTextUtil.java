package com.hirelens.search.matching.engine;

import com.hirelens.ai.entity.EnrichmentSkill;
import com.hirelens.ai.entity.ResumeEnrichment;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class MatchingTextUtil {

    private MatchingTextUtil() {}

    public static Set<String> normalizeSkills(Collection<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return Set.of();
        }
        return skills.stream()
                .filter(skill -> skill != null && !skill.isBlank())
                .map(skill -> skill.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public static Set<String> candidateSkills(
            com.hirelens.candidate.entity.Candidate candidate,
            ResumeEnrichment enrichment) {
        Set<String> skills = new LinkedHashSet<>(normalizeSkills(candidate.getSkills()));
        if (enrichment != null) {
            for (EnrichmentSkill skill : enrichment.getSkills()) {
                if (skill.getNormalizedName() != null && !skill.getNormalizedName().isBlank()) {
                    skills.add(skill.getNormalizedName().toLowerCase(Locale.ROOT));
                } else if (skill.getName() != null && !skill.getName().isBlank()) {
                    skills.add(skill.getName().trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        return skills;
    }

    public static double jaccardSimilarity(Set<String> left, Set<String> right) {
        if (left.isEmpty() && right.isEmpty()) {
            return 0.5;
        }
        if (left.isEmpty() || right.isEmpty()) {
            return 0.0;
        }
        Set<String> intersection = new LinkedHashSet<>(left);
        intersection.retainAll(right);
        Set<String> union = new LinkedHashSet<>(left);
        union.addAll(right);
        return (double) intersection.size() / union.size();
    }

    public static boolean containsToken(String haystack, String needle) {
        if (haystack == null || needle == null || needle.isBlank()) {
            return false;
        }
        return haystack.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
    }

    public static String joinSample(Set<String> values, int limit) {
        return values.stream().limit(limit).collect(Collectors.joining(", "));
    }
}
