package com.hirelens.search.matching.engine.scorer;

import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.matching.engine.MatchingTextUtil;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class SkillsMatchScorer implements FactorScorer {

    private static final Pattern SKILL_TOKEN =
            Pattern.compile("[a-zA-Z][a-zA-Z0-9+#.\\-]{1,31}");

    @Override
    public String factorName() {
        return "skills";
    }

    @Override
    public FactorScore score(MatchContext context) {
        Set<String> candidateSkills =
                MatchingTextUtil.candidateSkills(
                        context.candidate(), context.enrichment().orElse(null));
        Set<String> jobSkills = MatchingTextUtil.normalizeSkills(context.job().getSkills());

        if (jobSkills.isEmpty()) {
            jobSkills = extractSkillsFromText(context.job().getDescription());
            jobSkills.addAll(extractSkillsFromText(context.job().getTitle()));
        }

        double raw = MatchingTextUtil.jaccardSimilarity(candidateSkills, jobSkills);
        Set<String> overlap = new LinkedHashSet<>(candidateSkills);
        overlap.retainAll(jobSkills);

        String detail;
        if (overlap.isEmpty()) {
            detail = "No overlapping skills detected";
        } else {
            detail =
                    "Matched skills: "
                            + MatchingTextUtil.joinSample(overlap, 5)
                            + " ("
                            + overlap.size()
                            + " overlap)";
        }
        return new FactorScore(factorName(), raw, detail);
    }

    private Set<String> extractSkillsFromText(String text) {
        Set<String> skills = new LinkedHashSet<>();
        if (text == null || text.isBlank()) {
            return skills;
        }
        var matcher = SKILL_TOKEN.matcher(text);
        while (matcher.find()) {
            String token = matcher.group().toLowerCase(Locale.ROOT);
            if (token.length() >= 2) {
                skills.add(token);
            }
        }
        return skills;
    }
}
