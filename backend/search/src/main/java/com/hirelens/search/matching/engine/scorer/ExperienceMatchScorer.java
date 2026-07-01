package com.hirelens.search.matching.engine.scorer;

import com.hirelens.ai.entity.EnrichmentExperience;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.matching.engine.MatchingTextUtil;
import org.springframework.stereotype.Component;

@Component
public class ExperienceMatchScorer implements FactorScorer {

    @Override
    public String factorName() {
        return "experience";
    }

    @Override
    public FactorScore score(MatchContext context) {
        String candidateText = buildCandidateExperienceText(context);
        String jobText =
                (context.job().getTitle() == null ? "" : context.job().getTitle())
                        + " "
                        + (context.job().getDescription() == null
                                ? ""
                                : context.job().getDescription());

        if (candidateText.isBlank()) {
            return new FactorScore(factorName(), 0.0, "No experience information on profile");
        }

        String[] tokens = candidateText.toLowerCase().split("\\W+");
        int hits = 0;
        int checked = 0;
        for (String token : tokens) {
            if (token.length() < 3) {
                continue;
            }
            checked++;
            if (MatchingTextUtil.containsToken(jobText, token)) {
                hits++;
            }
        }

        double raw = checked == 0 ? 0.0 : Math.min(1.0, (double) hits / Math.min(checked, 8));
        String detail =
                hits == 0
                        ? "Experience does not align with job requirements"
                        : "Experience keywords overlap with job description";
        return new FactorScore(factorName(), raw, detail);
    }

    private String buildCandidateExperienceText(MatchContext context) {
        StringBuilder text = new StringBuilder();
        if (context.candidate().getExperienceSummary() != null) {
            text.append(context.candidate().getExperienceSummary()).append(' ');
        }
        if (context.candidate().getHeadline() != null) {
            text.append(context.candidate().getHeadline()).append(' ');
        }
        context.enrichment()
                .ifPresent(
                        enrichment -> {
                            for (EnrichmentExperience experience : enrichment.getExperiences()) {
                                if (experience.getTitle() != null) {
                                    text.append(experience.getTitle()).append(' ');
                                }
                                if (experience.getCompany() != null) {
                                    text.append(experience.getCompany()).append(' ');
                                }
                                if (experience.getSummary() != null) {
                                    text.append(experience.getSummary()).append(' ');
                                }
                            }
                        });
        return text.toString().trim();
    }
}
