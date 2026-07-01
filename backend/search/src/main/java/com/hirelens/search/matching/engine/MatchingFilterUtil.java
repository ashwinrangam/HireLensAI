package com.hirelens.search.matching.engine;

import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.CandidateJobSimilarityService;
import com.hirelens.search.matching.JobMatchFilter;

public final class MatchingFilterUtil {

    private MatchingFilterUtil() {}

    public static boolean passesJobFilter(Job job, JobMatchFilter filter) {
        return CandidateJobSimilarityService.passesFilter(job, filter);
    }

    public static boolean passesCandidateFilter(
            com.hirelens.candidate.entity.Candidate candidate, JobMatchFilter filter) {
        if (filter == null || !filter.hasFilters()) {
            return true;
        }
        if (filter.location() != null && !filter.location().isBlank()) {
            String candidateLocation = candidate.getLocation();
            if (candidateLocation == null
                    || !candidateLocation
                            .toLowerCase(java.util.Locale.ROOT)
                            .contains(filter.location().toLowerCase(java.util.Locale.ROOT))) {
                return false;
            }
        }
        if (filter.skills() != null && !filter.skills().isEmpty()) {
            var candidateSkills = MatchingTextUtil.normalizeSkills(candidate.getSkills());
            var required = MatchingTextUtil.normalizeSkills(filter.skills());
            if (candidateSkills.stream().noneMatch(required::contains)) {
                return false;
            }
        }
        if (filter.experienceLevel() != null && !filter.experienceLevel().isBlank()) {
            String needle = filter.experienceLevel().toLowerCase(java.util.Locale.ROOT);
            String headline =
                    candidate.getHeadline() == null ? "" : candidate.getHeadline().toLowerCase(java.util.Locale.ROOT);
            String summary =
                    candidate.getExperienceSummary() == null
                            ? ""
                            : candidate.getExperienceSummary().toLowerCase(java.util.Locale.ROOT);
            if (!headline.contains(needle) && !summary.contains(needle)) {
                return false;
            }
        }
        return true;
    }
}
