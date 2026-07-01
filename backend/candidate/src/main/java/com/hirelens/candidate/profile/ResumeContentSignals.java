package com.hirelens.candidate.profile;

import java.util.Locale;
import java.util.regex.Pattern;

public final class ResumeContentSignals {

    private static final Pattern EDUCATION_PATTERN =
            Pattern.compile(
                    "\\b(bachelor|master|mba|ph\\.?d|b\\.?s\\.?|m\\.?s\\.?|b\\.?a\\.?|m\\.?a\\.?"
                            + "|university|college|school|education|degree|diploma|graduate)\\b",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern PROJECTS_PATTERN =
            Pattern.compile(
                    "\\b(project|portfolio|github|gitlab|bitbucket|open source|side project|built"
                            + "|developed|capstone|hackathon)\\b",
                    Pattern.CASE_INSENSITIVE);

    private ResumeContentSignals() {}

    public static boolean containsEducationSignals(String text) {
        return matches(text, EDUCATION_PATTERN);
    }

    public static boolean containsProjectSignals(String text) {
        return matches(text, PROJECTS_PATTERN);
    }

    private static boolean matches(String text, Pattern pattern) {
        if (text == null || text.isBlank()) {
            return false;
        }
        return pattern.matcher(text.toLowerCase(Locale.ROOT)).find();
    }
}
