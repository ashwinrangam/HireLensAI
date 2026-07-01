package com.hirelens.ai.summary;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class SourceHashComputer {

    public String compute(CandidateJobSummaryInput input) {
        String payload =
                String.join(
                        "|",
                        String.valueOf(input.candidateId()),
                        nullToEmpty(input.firstName()),
                        nullToEmpty(input.lastName()),
                        nullToEmpty(input.headline()),
                        nullToEmpty(input.location()),
                        nullToEmpty(input.experienceSummary()),
                        joinSorted(input.candidateSkills()),
                        nullToEmpty(input.resumeText()),
                        String.valueOf(input.enrichmentId()),
                        joinSorted(input.enrichmentSkills()),
                        joinSorted(input.enrichmentDomains()),
                        nullToEmpty(input.enrichmentSeniority()),
                        joinSorted(input.enrichmentExperienceTitles()),
                        nullToEmpty(input.jobTitle()),
                        nullToEmpty(input.jobDescription()),
                        nullToEmpty(input.jobLocation()),
                        joinSorted(input.jobSkills()));

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }

    private static String joinSorted(List<String> values) {
        return values.stream()
                .map(value -> value == null ? "" : value.trim().toLowerCase(Locale.ROOT))
                .filter(value -> !value.isEmpty())
                .sorted()
                .collect(Collectors.joining(","));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
