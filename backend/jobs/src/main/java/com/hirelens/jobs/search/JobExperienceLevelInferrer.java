package com.hirelens.jobs.search;

import com.hirelens.jobs.entity.ExperienceLevel;
import com.hirelens.jobs.entity.Job;
import java.util.Locale;

public final class JobExperienceLevelInferrer {

    private JobExperienceLevelInferrer() {}

    public static ExperienceLevel infer(Job job) {
        String title = job.getTitle() == null ? "" : job.getTitle().toLowerCase(Locale.ROOT);
        String description =
                job.getDescription() == null ? "" : job.getDescription().toLowerCase(Locale.ROOT);
        String combined = title + " " + description;

        if (containsAny(combined, "intern", "internship", "co-op", "co op")) {
            return ExperienceLevel.INTERN;
        }
        if (containsAny(
                combined,
                "chief",
                "cto",
                "ceo",
                "vp ",
                "vice president",
                "director",
                "executive")) {
            return ExperienceLevel.EXECUTIVE;
        }
        if (containsAny(
                combined,
                "principal",
                "staff engineer",
                "staff software",
                "lead engineer",
                "lead developer",
                "lead platform",
                "engineering lead",
                "tech lead",
                "team lead")) {
            return ExperienceLevel.LEAD;
        }
        if (containsAny(
                combined,
                "senior",
                "sr.",
                "sr ",
                "iii",
                "level 3",
                "l5",
                "l6")) {
            return ExperienceLevel.SENIOR;
        }
        if (containsAny(
                combined,
                "junior",
                "jr.",
                "jr ",
                "entry level",
                "entry-level",
                "graduate",
                "associate",
                "i ",
                "level 1",
                "l3",
                "l4")) {
            return ExperienceLevel.ENTRY;
        }
        if (containsAny(combined, "mid level", "mid-level", "intermediate", "ii ", "level 2")) {
            return ExperienceLevel.MID;
        }
        return ExperienceLevel.MID;
    }

    public static boolean matchesFilter(Job job, ExperienceLevel filterLevel) {
        if (filterLevel == null) {
            return true;
        }
        ExperienceLevel inferred = infer(job);
        return inferred == filterLevel;
    }

    private static boolean containsAny(String haystack, String... needles) {
        for (String needle : needles) {
            if (haystack.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
