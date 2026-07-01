package com.hirelens.search.matching.explanation;

import com.hirelens.ai.entity.EnrichmentSkill;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.matching.engine.MatchingTextUtil;
import com.hirelens.search.matching.explanation.dto.MissingSkillItem;
import com.hirelens.search.matching.explanation.dto.MissingSkills;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class MissingSkillsDetector {

    public MissingSkills detect(MatchContext context) {
        Set<String> candidateSkills =
                MatchingTextUtil.candidateSkills(
                        context.candidate(), context.enrichment().orElse(null));
        Set<String> jobSkills = MatchingTextUtil.normalizeSkills(context.job().getSkills());
        Set<String> enrichmentOnlySkills = enrichmentOnlySkills(context, candidateSkills);

        List<MissingSkillItem> required = new ArrayList<>();
        List<MissingSkillItem> preferred = new ArrayList<>();
        List<MissingSkillItem> optional = new ArrayList<>();

        for (String jobSkill : jobSkills) {
            if (candidateSkills.contains(jobSkill)) {
                continue;
            }
            if (hasPartialEnrichmentMatch(jobSkill, context.enrichment().orElse(null))) {
                preferred.add(
                        new MissingSkillItem(
                                displaySkill(jobSkill),
                                "Related experience appears in your resume enrichment; highlight "
                                        + displaySkill(jobSkill)
                                        + " more clearly on your profile."));
                continue;
            }
            required.add(
                    new MissingSkillItem(
                            displaySkill(jobSkill),
                            "Add "
                                    + displaySkill(jobSkill)
                                    + " to your profile or resume to strengthen this match."));
        }

        for (String enrichmentSkill : enrichmentOnlySkills) {
            if (jobSkills.contains(enrichmentSkill)) {
                continue;
            }
            optional.add(
                    new MissingSkillItem(
                            displaySkill(enrichmentSkill),
                            "Optional stretch skill from enrichment that could differentiate your application."));
        }

        return new MissingSkills(List.copyOf(required), List.copyOf(preferred), List.copyOf(optional));
    }

    private Set<String> enrichmentOnlySkills(MatchContext context, Set<String> candidateSkills) {
        Set<String> enrichmentSkills = new LinkedHashSet<>();
        ResumeEnrichment enrichment = context.enrichment().orElse(null);
        if (enrichment == null) {
            return enrichmentSkills;
        }
        for (EnrichmentSkill skill : enrichment.getSkills()) {
            String normalized =
                    skill.getNormalizedName() == null || skill.getNormalizedName().isBlank()
                            ? skill.getName()
                            : skill.getNormalizedName();
            if (normalized == null || normalized.isBlank()) {
                continue;
            }
            String value = normalized.trim().toLowerCase(Locale.ROOT);
            if (!candidateSkills.contains(value)) {
                enrichmentSkills.add(value);
            }
        }
        return enrichmentSkills;
    }

    private boolean hasPartialEnrichmentMatch(String jobSkill, ResumeEnrichment enrichment) {
        if (enrichment == null) {
            return false;
        }
        for (EnrichmentSkill skill : enrichment.getSkills()) {
            String normalized =
                    skill.getNormalizedName() == null || skill.getNormalizedName().isBlank()
                            ? skill.getName()
                            : skill.getNormalizedName();
            if (normalized == null || normalized.isBlank()) {
                continue;
            }
            String candidate = normalized.trim().toLowerCase(Locale.ROOT);
            if (candidate.equals(jobSkill) || candidate.contains(jobSkill) || jobSkill.contains(candidate)) {
                return true;
            }
        }
        return false;
    }

    private String displaySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return skill;
        }
        return Character.toUpperCase(skill.charAt(0)) + skill.substring(1);
    }
}
