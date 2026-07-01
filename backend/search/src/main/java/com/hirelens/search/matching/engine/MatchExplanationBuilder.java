package com.hirelens.search.matching.engine;

import com.hirelens.search.matching.engine.dto.MatchExplanations;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class MatchExplanationBuilder {

    private static final double STRONG_THRESHOLD = 0.7;
    private static final double WEAK_THRESHOLD = 0.35;

    public MatchExplanations buildExplanations(
            MatchContext context, Map<String, FactorScore> factorScores) {
        List<String> positives = new ArrayList<>();
        List<String> negatives = new ArrayList<>();

        factorScores.forEach(
                (factor, score) -> {
                    if (score.rawScore() >= STRONG_THRESHOLD) {
                        positives.add(capitalizeFirst(score.detail()));
                    } else if (score.rawScore() <= WEAK_THRESHOLD) {
                        negatives.add(capitalizeFirst(score.detail()));
                    }
                });

        List<String> missingSkills = findMissingSkills(context);
        negatives.addAll(missingSkills.stream().map(skill -> "Missing skill: " + skill).toList());

        if (positives.isEmpty() && !negatives.isEmpty()) {
            positives.add("Partial profile overlap with job requirements");
        }
        if (negatives.isEmpty() && !positives.isEmpty()) {
            negatives.add("Review full job description for additional requirements");
        }

        return new MatchExplanations(List.copyOf(positives), List.copyOf(negatives));
    }

    public String summarize(MatchExplanations explanations) {
        if (explanations.positives() != null && !explanations.positives().isEmpty()) {
            return truncateToFirstSentence(explanations.positives().get(0));
        }
        if (explanations.negatives() != null && !explanations.negatives().isEmpty()) {
            return truncateToFirstSentence(explanations.negatives().get(0));
        }
        return "Match score based on profile and job alignment.";
    }

    public List<String> extractStrengths(MatchExplanations explanations) {
        if (explanations.positives() == null) {
            return List.of();
        }
        return explanations.positives().stream().limit(5).toList();
    }

    public List<String> extractMissingSkills(MatchExplanations explanations) {
        if (explanations.negatives() == null) {
            return List.of();
        }
        return explanations.negatives().stream()
                .filter(item -> item.startsWith("Missing skill:"))
                .map(item -> item.substring("Missing skill:".length()).trim())
                .limit(10)
                .toList();
    }

    private List<String> findMissingSkills(MatchContext context) {
        Set<String> candidateSkills =
                MatchingTextUtil.candidateSkills(
                        context.candidate(), context.enrichment().orElse(null));
        Set<String> jobSkills = MatchingTextUtil.normalizeSkills(context.job().getSkills());
        if (jobSkills.isEmpty()) {
            return List.of();
        }

        Set<String> missing = new LinkedHashSet<>(jobSkills);
        missing.removeAll(candidateSkills);
        return missing.stream().limit(5).toList();
    }

    private String truncateToFirstSentence(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        int end = text.indexOf('.');
        if (end > 0 && end < text.length() - 1) {
            return text.substring(0, end + 1);
        }
        return text.length() > 160 ? text.substring(0, 157) + "..." : text;
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }
}
