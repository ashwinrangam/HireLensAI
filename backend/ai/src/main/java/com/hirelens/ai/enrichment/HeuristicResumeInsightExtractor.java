package com.hirelens.ai.enrichment;

import com.hirelens.ai.dto.EnrichmentExtractionResponse;
import com.hirelens.ai.dto.EnrichmentExtractionResponse.ExtractedDomainDto;
import com.hirelens.ai.dto.EnrichmentExtractionResponse.ExtractedExperienceDto;
import com.hirelens.ai.dto.EnrichmentExtractionResponse.ExtractedSeniorityDto;
import com.hirelens.ai.dto.EnrichmentExtractionResponse.ExtractedSkillDto;
import com.hirelens.ai.dto.EnrichmentExtractionResponse.ExtractedTitleDto;
import com.hirelens.ai.entity.SeniorityLevel;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class HeuristicResumeInsightExtractor implements ResumeInsightExtractor {

    private static final Map<String, String> TECH_SKILLS =
            Map.ofEntries(
                    Map.entry("java", "Java"),
                    Map.entry("spring boot", "Spring Boot"),
                    Map.entry("spring", "Spring"),
                    Map.entry("python", "Python"),
                    Map.entry("aws", "AWS"),
                    Map.entry("kubernetes", "Kubernetes"),
                    Map.entry("docker", "Docker"),
                    Map.entry("postgresql", "PostgreSQL"),
                    Map.entry("kafka", "Kafka"),
                    Map.entry("react", "React"),
                    Map.entry("typescript", "TypeScript"),
                    Map.entry("javascript", "JavaScript"));

    private static final Map<String, String> SOFT_SKILLS =
            Map.ofEntries(
                    Map.entry("leadership", "Leadership"),
                    Map.entry("communication", "Communication"),
                    Map.entry("mentoring", "Mentoring"),
                    Map.entry("collaboration", "Collaboration"),
                    Map.entry("problem solving", "Problem Solving"));

    private static final Map<String, String> DOMAIN_KEYWORDS =
            Map.ofEntries(
                    Map.entry("healthcare", "healthcare"),
                    Map.entry("hospital", "healthcare"),
                    Map.entry("retail", "retail"),
                    Map.entry("fintech", "fintech"),
                    Map.entry("bank", "fintech"),
                    Map.entry("machine learning", "ai"),
                    Map.entry(" artificial intelligence", "ai"),
                    Map.entry("cloud", "cloud"),
                    Map.entry("ecommerce", "ecommerce"),
                    Map.entry("e-commerce", "ecommerce"),
                    Map.entry("logistics", "logistics"),
                    Map.entry("qsr", "qsr"),
                    Map.entry("restaurant", "qsr"));

    private static final Pattern EXPERIENCE_BLOCK =
            Pattern.compile(
                    "(?i)([A-Z][A-Za-z0-9& .'-]{2,})\\s*[-|@]\\s*([A-Za-z0-9 .&/'-]{3,})\\s*(\\d{4}(?:\\s*[-–]\\s*(?:\\d{4}|present|current))?)?");

    private static final Pattern TITLE_PATTERN =
            Pattern.compile(
                    "(?i)\\b((?:senior|lead|staff|principal|junior|entry[- ]level|director|manager|architect|engineer|developer|consultant|analyst)[^\\n]{0,60})");

    @Override
    public EnrichmentExtractionResponse extract(String resumeText) {
        if (resumeText == null || resumeText.isBlank()) {
            throw new com.hirelens.ai.exception.EnrichmentProcessingException(
                    "Resume text is empty");
        }

        String normalizedText = resumeText.toLowerCase(Locale.ROOT);
        List<ExtractedSkillDto> skills = extractSkills(normalizedText, resumeText);
        List<ExtractedExperienceDto> experiences = extractExperiences(resumeText);
        List<ExtractedTitleDto> titles = extractTitles(resumeText);
        List<ExtractedDomainDto> domains = extractDomains(normalizedText);
        ExtractedSeniorityDto seniority = inferSeniority(normalizedText, titles);

        return new EnrichmentExtractionResponse(skills, experiences, titles, domains, seniority);
    }

    private List<ExtractedSkillDto> extractSkills(String normalizedText, String originalText) {
        Map<String, ExtractedSkillDto> deduped = new LinkedHashMap<>();

        TECH_SKILLS.forEach(
                (keyword, canonical) -> {
                    if (containsSkill(normalizedText, originalText, keyword)) {
                        deduped.putIfAbsent(
                                canonical.toLowerCase(Locale.ROOT),
                                new ExtractedSkillDto(
                                        canonical, "TECHNICAL", confidence(0.82, canonical)));
                    }
                });

        SOFT_SKILLS.forEach(
                (keyword, canonical) -> {
                    if (containsSkill(normalizedText, originalText, keyword)) {
                        deduped.putIfAbsent(
                                canonical.toLowerCase(Locale.ROOT),
                                new ExtractedSkillDto(
                                        canonical, "SOFT", confidence(0.75, canonical)));
                    }
                });

        Arrays.stream(originalText.split("[\\n,;•|-]"))
                .map(String::trim)
                .filter(part -> part.length() >= 2 && part.length() <= 40)
                .filter(part -> Character.isUpperCase(part.charAt(0)))
                .filter(part -> !part.equalsIgnoreCase("skills"))
                .filter(part -> !part.equalsIgnoreCase("experience"))
                .forEach(
                        part -> {
                            String key = part.toLowerCase(Locale.ROOT);
                            if (!deduped.containsKey(key) && !part.contains(" ")) {
                                deduped.put(
                                        key,
                                        new ExtractedSkillDto(
                                                part, "TECHNICAL", confidence(0.55, part)));
                            }
                        });

        return new ArrayList<>(deduped.values());
    }

    private boolean containsSkill(String normalizedText, String originalText, String keyword) {
        return normalizedText.contains(keyword)
                || originalText.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private List<ExtractedExperienceDto> extractExperiences(String resumeText) {
        List<ExtractedExperienceDto> experiences = new ArrayList<>();
        Matcher matcher = EXPERIENCE_BLOCK.matcher(resumeText);
        while (matcher.find() && experiences.size() < 8) {
            String company = trimToNull(matcher.group(1));
            String title = trimToNull(matcher.group(2));
            String dates = trimToNull(matcher.group(3));

            List<String> unclear = new ArrayList<>();
            if (company == null) {
                unclear.add("company");
            }
            if (title == null) {
                unclear.add("title");
            }
            if (dates == null) {
                unclear.add("dates");
            }

            String startDate = null;
            String endDate = null;
            if (dates != null) {
                String[] parts = dates.split("\\s*[-–]\\s*");
                startDate = parts[0].trim();
                endDate = parts.length > 1 ? parts[1].trim() : "present";
            }

            experiences.add(
                    new ExtractedExperienceDto(
                            company,
                            title,
                            startDate,
                            endDate,
                            null,
                            unclear.isEmpty() ? List.of() : unclear));
        }

        if (experiences.isEmpty()) {
            experiences.add(
                    new ExtractedExperienceDto(
                            null,
                            extractHeadlineTitle(resumeText),
                            null,
                            null,
                            summarizeFirstParagraph(resumeText),
                            List.of("company", "dates")));
        }
        return experiences;
    }

    private List<ExtractedTitleDto> extractTitles(String resumeText) {
        Set<String> seen = new LinkedHashSet<>();
        List<ExtractedTitleDto> titles = new ArrayList<>();
        Matcher matcher = TITLE_PATTERN.matcher(resumeText);
        boolean first = true;
        while (matcher.find() && titles.size() < 6) {
            String title = trimToNull(matcher.group(1));
            if (title == null || !seen.add(title.toLowerCase(Locale.ROOT))) {
                continue;
            }
            titles.add(new ExtractedTitleDto(title, mapRoleCategory(title), first));
            first = false;
        }

        if (titles.isEmpty()) {
            String fallback = extractHeadlineTitle(resumeText);
            if (fallback != null) {
                titles.add(new ExtractedTitleDto(fallback, mapRoleCategory(fallback), true));
            }
        }
        return titles;
    }

    private List<ExtractedDomainDto> extractDomains(String normalizedText) {
        Map<String, ExtractedDomainDto> domains = new LinkedHashMap<>();
        DOMAIN_KEYWORDS.forEach(
                (keyword, domain) -> {
                    if (normalizedText.contains(keyword)) {
                        domains.putIfAbsent(
                                domain, new ExtractedDomainDto(domain, confidence(0.7, domain)));
                    }
                });
        return new ArrayList<>(domains.values());
    }

    private ExtractedSeniorityDto inferSeniority(
            String normalizedText, List<ExtractedTitleDto> titles) {
        for (ExtractedTitleDto title : titles) {
            String lower = title.title().toLowerCase(Locale.ROOT);
            if (containsWord(lower, "senior") || lower.contains("sr ")) {
                return new ExtractedSeniorityDto(
                        SeniorityLevel.SENIOR.name(), confidence(0.9, "senior"));
            }
        }

        String combined = normalizedText;
        if (!titles.isEmpty()) {
            combined = combined + " " + titles.get(0).title().toLowerCase(Locale.ROOT);
        }

        if (combined.contains("principal") || combined.contains("distinguished")) {
            return new ExtractedSeniorityDto(
                    SeniorityLevel.PRINCIPAL.name(), confidence(0.88, "principal"));
        }
        if (combined.contains("architect")) {
            return new ExtractedSeniorityDto(
                    SeniorityLevel.ARCHITECT.name(), confidence(0.86, "architect"));
        }
        if (combined.contains("director")
                || combined.contains("vp ")
                || combined.contains("vice president")) {
            return new ExtractedSeniorityDto(
                    SeniorityLevel.EXECUTIVE.name(), confidence(0.84, "executive"));
        }
        if (combined.contains("manager") || combined.contains("head of")) {
            return new ExtractedSeniorityDto(
                    SeniorityLevel.MANAGER.name(), confidence(0.82, "manager"));
        }
        if (combined.contains("senior") || combined.contains("sr ")) {
            return new ExtractedSeniorityDto(
                    SeniorityLevel.SENIOR.name(), confidence(0.83, "senior"));
        }
        if (containsWord(combined, "lead") && !combined.contains("leadership")) {
            return new ExtractedSeniorityDto(SeniorityLevel.LEAD.name(), confidence(0.8, "lead"));
        }
        if (combined.contains("junior") || combined.contains("jr ")) {
            return new ExtractedSeniorityDto(
                    SeniorityLevel.JUNIOR.name(), confidence(0.78, "junior"));
        }
        if (combined.contains("intern") || combined.contains("entry")) {
            return new ExtractedSeniorityDto(
                    SeniorityLevel.ENTRY.name(), confidence(0.76, "entry"));
        }
        return new ExtractedSeniorityDto(SeniorityLevel.MID.name(), confidence(0.65, "mid"));
    }

    private String mapRoleCategory(String title) {
        String lower = title.toLowerCase(Locale.ROOT);
        if (lower.contains("engineer") || lower.contains("developer")) {
            return "Engineering";
        }
        if (lower.contains("manager") || lower.contains("director")) {
            return "Management";
        }
        if (lower.contains("architect")) {
            return "Architecture";
        }
        if (lower.contains("analyst")) {
            return "Analysis";
        }
        if (lower.contains("consultant")) {
            return "Consulting";
        }
        return "General";
    }

    private String extractHeadlineTitle(String resumeText) {
        return resumeText
                .lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .findFirst()
                .orElse(null);
    }

    private String summarizeFirstParagraph(String resumeText) {
        return resumeText
                .lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .skip(1)
                .findFirst()
                .orElse(null);
    }

    private BigDecimal confidence(double base, String token) {
        double adjusted = Math.min(0.98, base + Math.min(token.length(), 20) * 0.002);
        return BigDecimal.valueOf(adjusted).setScale(4, RoundingMode.HALF_UP);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private boolean containsWord(String text, String word) {
        return Pattern.compile("\\b" + Pattern.quote(word) + "\\b", Pattern.CASE_INSENSITIVE)
                .matcher(text)
                .find();
    }
}
