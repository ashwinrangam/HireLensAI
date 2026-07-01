package com.hirelens.search.matching.explanation;

import com.hirelens.ai.entity.EnrichmentDomain;
import com.hirelens.ai.entity.EnrichmentSkill;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.util.SourceHashUtil;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class MatchExplanationSourceHashComputer {

    public String compute(MatchContext context) {
        Candidate candidate = context.candidate();
        Job job = context.job();
        ResumeEnrichment enrichment = context.enrichment().orElse(null);

        String payload =
                String.join(
                        "|",
                        String.valueOf(candidate.getId()),
                        nullToEmpty(candidate.getFirstName()),
                        nullToEmpty(candidate.getLastName()),
                        nullToEmpty(candidate.getHeadline()),
                        nullToEmpty(candidate.getLocation()),
                        nullToEmpty(candidate.getExperienceSummary()),
                        joinSorted(candidate.getSkills()),
                        enrichmentId(enrichment),
                        joinEnrichmentSkills(enrichment),
                        joinEnrichmentDomains(enrichment),
                        enrichmentSeniority(enrichment),
                        String.valueOf(job.getId()),
                        nullToEmpty(job.getTitle()),
                        nullToEmpty(job.getDescription()),
                        nullToEmpty(job.getLocation()),
                        joinSorted(job.getSkills()),
                        String.valueOf(job.getSalaryMin()),
                        String.valueOf(job.getSalaryMax()),
                        String.valueOf(job.getRemoteStatus()));

        return SourceHashUtil.sha256(payload);
    }

    private static String enrichmentId(ResumeEnrichment enrichment) {
        return enrichment == null ? "" : String.valueOf(enrichment.getId());
    }

    private static String enrichmentSeniority(ResumeEnrichment enrichment) {
        if (enrichment == null || enrichment.getSeniority() == null) {
            return "";
        }
        return enrichment.getSeniority().name();
    }

    private static String joinEnrichmentSkills(ResumeEnrichment enrichment) {
        if (enrichment == null) {
            return "";
        }
        return enrichment.getSkills().stream()
                .map(EnrichmentSkill::getNormalizedName)
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .sorted()
                .collect(Collectors.joining(","));
    }

    private static String joinEnrichmentDomains(ResumeEnrichment enrichment) {
        if (enrichment == null) {
            return "";
        }
        return enrichment.getDomains().stream()
                .map(EnrichmentDomain::getDomain)
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .sorted()
                .collect(Collectors.joining(","));
    }

    private static String joinSorted(java.util.Collection<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .sorted()
                .collect(Collectors.joining(","));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
