package com.hirelens.search.matching.explanation;

import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.matching.engine.MatchingTextUtil;
import com.hirelens.search.matching.engine.dto.MatchScoreResponse;
import com.hirelens.search.matching.explanation.dto.ContributorItem;
import com.hirelens.search.matching.explanation.dto.MatchedFactors;
import com.hirelens.search.matching.explanation.dto.MatchExplanationResponse;
import com.hirelens.search.matching.explanation.dto.MissingSkills;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class MatchExplanationGenerator {

    public static final String DISCLAIMER =
            "AI-assisted decision-support only. This explanation does not replace human "
                    + "recruiter judgment and should be verified before hiring decisions.";

    private static final int POSITIVE_THRESHOLD = 70;
    private static final int NEGATIVE_THRESHOLD = 45;

    public MatchExplanationResponse generate(
            MatchScoreResponse score,
            MatchContext context,
            List<FactorScore> factorScores,
            MissingSkills missingSkills,
            MatchExplanationAudience audience,
            boolean stale) {
        MatchedFactors matchedFactors = buildMatchedFactors(context, factorScores);
        List<ContributorItem> positiveContributors = buildContributors(factorScores, true);
        List<ContributorItem> negativeContributors = buildContributors(factorScores, false);
        String narrativeSummary =
                buildNarrativeSummary(
                        score, context.job().getTitle(), matchedFactors, missingSkills, audience);

        return new MatchExplanationResponse(
                score.totalScore(),
                score.breakdown(),
                matchedFactors,
                missingSkills,
                positiveContributors,
                negativeContributors,
                narrativeSummary,
                audience,
                stale,
                DISCLAIMER);
    }

    private MatchedFactors buildMatchedFactors(MatchContext context, List<FactorScore> factorScores) {
        Set<String> candidateSkills =
                MatchingTextUtil.candidateSkills(
                        context.candidate(), context.enrichment().orElse(null));
        Set<String> jobSkills = MatchingTextUtil.normalizeSkills(context.job().getSkills());
        Set<String> overlap = new LinkedHashSet<>(candidateSkills);
        overlap.retainAll(jobSkills);

        List<String> matchedSkillNames =
                overlap.stream()
                        .map(this::display)
                        .limit(8)
                        .toList();

        return new MatchedFactors(
                matchedSkillNames,
                detailForFactor(factorScores, "experience"),
                detailForFactor(factorScores, "domain"),
                detailForFactor(factorScores, "location"),
                detailForFactor(factorScores, "salary"));
    }

    private List<ContributorItem> buildContributors(List<FactorScore> factorScores, boolean positive) {
        List<ContributorItem> items = new ArrayList<>();
        for (FactorScore factorScore : factorScores) {
            int percentage = factorScore.asPercentage();
            boolean include =
                    positive ? percentage >= POSITIVE_THRESHOLD : percentage <= NEGATIVE_THRESHOLD;
            if (!include) {
                continue;
            }
            items.add(
                    new ContributorItem(
                            factorScore.factor(), factorScore.detail(), percentage));
        }
        return List.copyOf(items);
    }

    private String buildNarrativeSummary(
            MatchScoreResponse score,
            String rawJobTitle,
            MatchedFactors matchedFactors,
            MissingSkills missingSkills,
            MatchExplanationAudience audience) {
        String jobTitle =
                rawJobTitle == null || rawJobTitle.isBlank() ? "this role" : rawJobTitle;
        if (audience == MatchExplanationAudience.CANDIDATE) {
            if (score.totalScore() >= 75) {
                return "You are a strong fit for "
                        + jobTitle
                        + " with "
                        + matchedFactors.skills().size()
                        + " overlapping skills and solid alignment across key factors.";
            }
            if (!missingSkills.required().isEmpty()) {
                return "You partially match "
                        + jobTitle
                        + "; closing "
                        + missingSkills.required().size()
                        + " required skill gap"
                        + (missingSkills.required().size() == 1 ? "" : "s")
                        + " would improve your overall score.";
            }
            return "You have a moderate match for "
                    + jobTitle
                    + " based on your current profile and experience signals.";
        }

        if (score.totalScore() >= 75) {
            return "This applicant presents a strong match for "
                    + jobTitle
                    + " with meaningful overlap on skills and experience factors.";
        }
        if (!missingSkills.required().isEmpty()) {
            return "This applicant partially matches "
                    + jobTitle
                    + " but is missing "
                    + missingSkills.required().size()
                    + " required skill"
                    + (missingSkills.required().size() == 1 ? "" : "s")
                    + " worth reviewing in screening.";
        }
        return "This applicant shows moderate alignment with "
                + jobTitle
                + " based on the current profile and job requirements.";
    }

    private String detailForFactor(List<FactorScore> factorScores, String factorName) {
        return factorScores.stream()
                .filter(item -> factorName.equals(item.factor()))
                .map(FactorScore::detail)
                .findFirst()
                .orElse("No " + factorName + " signals available");
    }

    private String display(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
