package com.hirelens.search.matching.engine.scorer;

import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.matching.engine.MatchingTextUtil;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class DomainMatchScorer implements FactorScorer {

    private static final Set<String> DOMAIN_KEYWORDS =
            Set.of(
                    "engineer", "developer", "software", "platform", "backend", "frontend", "data",
                    "devops", "cloud", "security", "mobile", "product", "design", "analyst",
                    "manager", "lead", "architect", "scientist", "qa", "test");

    @Override
    public String factorName() {
        return "domain";
    }

    @Override
    public FactorScore score(MatchContext context) {
        String candidateDomain = extractDomain(context.candidate().getHeadline());
        if (candidateDomain.isBlank()) {
            candidateDomain = extractDomain(context.candidate().getExperienceSummary());
        }
        String jobDomain =
                extractDomain(context.job().getTitle()) + " " + extractDomain(context.job().getDescription());

        if (candidateDomain.isBlank()) {
            return new FactorScore(factorName(), 0.3, "Domain alignment could not be determined");
        }

        double raw =
                MatchingTextUtil.containsToken(jobDomain, candidateDomain) ? 1.0 : 0.2;
        String detail =
                raw >= 0.8
                        ? "Career domain aligns with the job role"
                        : "Career domain differs from the job role";
        return new FactorScore(factorName(), raw, detail);
    }

    private String extractDomain(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (String keyword : DOMAIN_KEYWORDS) {
            if (lower.contains(keyword)) {
                return keyword;
            }
        }
        return "";
    }
}
