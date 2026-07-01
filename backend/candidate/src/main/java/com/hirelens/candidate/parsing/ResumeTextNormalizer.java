package com.hirelens.candidate.parsing;

public final class ResumeTextNormalizer {

    private ResumeTextNormalizer() {}

    public static String normalize(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return text.lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .reduce((left, right) -> left + "\n" + right)
                .orElse("")
                .replaceAll("[ \\t\\f\\r\\u00A0]+", " ")
                .trim();
    }
}
