package com.hirelens.ai.summary;

import com.hirelens.ai.summary.CandidateJobSummaryResponse.SummaryGapItem;
import com.hirelens.ai.summary.CandidateJobSummaryResponse.SummaryStrengthItem;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CandidateJobSummaryGenerator {

    public CandidateJobSummaryResponse generate(CandidateJobSummaryInput input) {
        Set<String> candidateSkills = mergeSkills(input);
        Set<String> jobSkills = normalizeSkills(input.jobSkills());
        Set<String> matchingSkills = intersectSkills(candidateSkills, jobSkills);
        Set<String> missingSkills = differenceSkills(jobSkills, candidateSkills);

        int skillsScore =
                jobSkills.isEmpty()
                        ? ScoreNormalizer.normalize(candidateSkills.isEmpty() ? 40 : 75)
                        : ScoreNormalizer.normalize(
                                (matchingSkills.size() * 100.0) / jobSkills.size());

        int experienceScore = scoreExperience(input);
        int seniorityScore = scoreSeniority(input);
        int domainScore = scoreDomain(input);
        int locationScore = scoreLocation(input);

        int fitScore =
                ScoreNormalizer.weightedAverage(
                        skillsScore, experienceScore, seniorityScore, domainScore, locationScore);

        List<SummaryStrengthItem> strengths = buildStrengths(input, matchingSkills);
        List<SummaryGapItem> gaps = buildGaps(input, missingSkills, candidateSkills);

        return new CandidateJobSummaryResponse(
                fitScore,
                skillsScore,
                experienceScore,
                seniorityScore,
                domainScore,
                locationScore,
                strengths,
                gaps);
    }

    private Set<String> mergeSkills(CandidateJobSummaryInput input) {
        Set<String> skills = new LinkedHashSet<>();
        skills.addAll(normalizeSkills(input.candidateSkills()));
        skills.addAll(normalizeSkills(input.enrichmentSkills()));
        if (input.resumeText() != null) {
            for (String jobSkill : input.jobSkills()) {
                if (containsIgnoreCase(input.resumeText(), jobSkill)) {
                    skills.add(normalizeSkill(jobSkill));
                }
            }
        }
        return skills;
    }

    private int scoreExperience(CandidateJobSummaryInput input) {
        int score = 35;
        if (input.experienceSummary() != null && !input.experienceSummary().isBlank()) {
            score += 20;
        }
        if (!input.enrichmentExperienceTitles().isEmpty()) {
            score += 25;
        }
        if (input.resumeText() != null && input.resumeText().toLowerCase(Locale.ROOT).contains("experience")) {
            score += 10;
        }
        if (containsAny(input.resumeText(), "project", "built", "delivered", "led")) {
            score += 10;
        }
        return ScoreNormalizer.normalize(score);
    }

    private int scoreSeniority(CandidateJobSummaryInput input) {
        String jobText =
                (nullToEmpty(input.jobTitle()) + " " + nullToEmpty(input.jobDescription()))
                        .toLowerCase(Locale.ROOT);
        String candidateSeniority = nullToEmpty(input.enrichmentSeniority()).toLowerCase(Locale.ROOT);

        if (candidateSeniority.isBlank()) {
            return 55;
        }

        boolean jobWantsSenior = jobText.contains("senior") || jobText.contains("lead");
        boolean jobWantsJunior = jobText.contains("junior") || jobText.contains("entry");
        boolean candidateSenior =
                candidateSeniority.contains("senior")
                        || candidateSeniority.contains("lead")
                        || candidateSeniority.contains("principal");
        boolean candidateJunior =
                candidateSeniority.contains("junior") || candidateSeniority.contains("entry");

        if (jobWantsSenior && candidateSenior) {
            return 90;
        }
        if (jobWantsJunior && candidateJunior) {
            return 85;
        }
        if (jobWantsSenior && candidateJunior) {
            return 45;
        }
        if (jobWantsJunior && candidateSenior) {
            return 60;
        }
        return 75;
    }

    private int scoreDomain(CandidateJobSummaryInput input) {
        Set<String> jobDomains = extractDomains(input.jobDescription(), input.jobTitle());
        Set<String> candidateDomains = normalizeSkills(input.enrichmentDomains());

        if (jobDomains.isEmpty()) {
            return candidateDomains.isEmpty() ? 60 : 70;
        }

        long overlap =
                jobDomains.stream().filter(candidateDomains::contains).count();
        if (overlap > 0) {
            return ScoreNormalizer.normalize((overlap * 100.0) / jobDomains.size());
        }

        String combined =
                (nullToEmpty(input.resumeText()) + " " + nullToEmpty(input.experienceSummary()))
                        .toLowerCase(Locale.ROOT);
        boolean textualMatch =
                jobDomains.stream().anyMatch(domain -> combined.contains(domain.toLowerCase(Locale.ROOT)));
        return textualMatch ? 65 : 40;
    }

    private int scoreLocation(CandidateJobSummaryInput input) {
        String jobLocation = nullToEmpty(input.jobLocation()).toLowerCase(Locale.ROOT);
        String candidateLocation = nullToEmpty(input.location()).toLowerCase(Locale.ROOT);

        if (jobLocation.isBlank() || candidateLocation.isBlank()) {
            return 70;
        }
        if (jobLocation.contains("remote") || candidateLocation.contains("remote")) {
            return 85;
        }
        if (jobLocation.equals(candidateLocation)) {
            return 95;
        }
        if (jobLocation.contains(candidateLocation) || candidateLocation.contains(jobLocation)) {
            return 80;
        }
        return 50;
    }

    private List<SummaryStrengthItem> buildStrengths(
            CandidateJobSummaryInput input, Set<String> matchingSkills) {
        List<SummaryStrengthItem> strengths = new ArrayList<>();

        matchingSkills.stream()
                .limit(5)
                .forEach(
                        skill ->
                                strengths.add(
                                        new SummaryStrengthItem(
                                                "SKILLS",
                                                "Matching skill: " + skill,
                                                "Candidate profile or resume shows experience with "
                                                        + skill
                                                        + ", which aligns with the job requirements.")));

        if (!input.enrichmentExperienceTitles().isEmpty()) {
            String title = input.enrichmentExperienceTitles().get(0);
            strengths.add(
                    new SummaryStrengthItem(
                            "EXPERIENCE",
                            "Relevant role: " + title,
                            "Resume enrichment identified prior experience as "
                                    + title
                                    + " that may transfer to this opening."));
        }

        if (containsAny(input.resumeText(), "certified", "certification", "certificate")) {
            strengths.add(
                    new SummaryStrengthItem(
                            "CERTIFICATIONS",
                            "Professional certifications noted",
                            "Resume mentions certifications that can support credibility for this role."));
        }

        Set<String> domains = normalizeSkills(input.enrichmentDomains());
        domains.stream()
                .limit(2)
                .forEach(
                        domain ->
                                strengths.add(
                                        new SummaryStrengthItem(
                                                "DOMAIN",
                                                "Domain exposure: " + domain,
                                                "Candidate background includes "
                                                        + domain
                                                        + " domain signals relevant to the job context.")));

        if (containsAny(input.resumeText(), "project", "portfolio", "built", "shipped")) {
            strengths.add(
                    new SummaryStrengthItem(
                            "PROJECTS",
                            "Demonstrated project delivery",
                            "Resume highlights hands-on project work that supports practical fit for the role."));
        }

        if (strengths.isEmpty()) {
            strengths.add(
                    new SummaryStrengthItem(
                            "PROFILE",
                            "Baseline profile available",
                            "Candidate provided profile and application materials for human review."));
        }

        return strengths;
    }

    private List<SummaryGapItem> buildGaps(
            CandidateJobSummaryInput input,
            Set<String> missingSkills,
            Set<String> candidateSkills) {
        List<SummaryGapItem> gaps = new ArrayList<>();

        missingSkills.stream()
                .limit(5)
                .forEach(
                        skill ->
                                gaps.add(
                                        new SummaryGapItem(
                                                "SKILLS",
                                                "Skill not evidenced: " + skill,
                                                "The job lists "
                                                        + skill
                                                        + " but it was not found in the candidate profile, resume, or enrichment data. Worth confirming in interview.")));

        if (input.experienceSummary() == null || input.experienceSummary().isBlank()) {
            gaps.add(
                    new SummaryGapItem(
                            "EXPERIENCE",
                            "Limited experience summary",
                            "Candidate profile lacks a written experience summary; reviewers may need resume-only context."));
        }

        if (input.enrichmentExperienceTitles().isEmpty()) {
            gaps.add(
                    new SummaryGapItem(
                            "EXPERIENCE",
                            "Sparse structured experience",
                            "Enrichment did not extract clear role history; experience depth should be validated manually."));
        }

        if (input.enrichmentDomains().isEmpty()) {
            gaps.add(
                    new SummaryGapItem(
                            "DOMAIN",
                            "Domain signals unclear",
                            "No strong domain tags were detected; consider probing industry familiarity during review."));
        }

        if (candidateSkills.isEmpty()) {
            gaps.add(
                    new SummaryGapItem(
                            "PROFILE",
                            "Incomplete skills profile",
                            "Candidate skills list is empty, which limits automated matching confidence."));
        }

        if (gaps.isEmpty()) {
            gaps.add(
                    new SummaryGapItem(
                            "PROFILE",
                            "No major automated gaps detected",
                            "Heuristic review found no standout gaps; human judgment remains essential."));
        }

        return gaps;
    }

    private Set<String> extractDomains(String description, String title) {
        String text = (nullToEmpty(title) + " " + nullToEmpty(description)).toLowerCase(Locale.ROOT);
        Set<String> domains = new LinkedHashSet<>();
        addIfContains(domains, text, "fintech", "fintech");
        addIfContains(domains, text, "healthcare", "healthcare");
        addIfContains(domains, text, "retail", "retail");
        addIfContains(domains, text, "cloud", "cloud");
        addIfContains(domains, text, "ecommerce", "ecommerce");
        addIfContains(domains, text, "logistics", "logistics");
        addIfContains(domains, text, "ai", "ai");
        return domains;
    }

    private void addIfContains(Set<String> domains, String text, String keyword, String domain) {
        if (text.contains(keyword)) {
            domains.add(domain);
        }
    }

    private Set<String> normalizeSkills(List<String> skills) {
        return skills.stream()
                .map(this::normalizeSkill)
                .filter(skill -> !skill.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private String normalizeSkill(String skill) {
        return skill == null ? "" : skill.trim();
    }

    private Set<String> intersectSkills(Set<String> left, Set<String> right) {
        return left.stream()
                .filter(skill -> containsSkill(right, skill))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<String> differenceSkills(Set<String> jobSkills, Set<String> candidateSkills) {
        return jobSkills.stream()
                .filter(skill -> !containsSkill(candidateSkills, skill))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private boolean containsSkill(Set<String> skills, String target) {
        String normalizedTarget = target.toLowerCase(Locale.ROOT);
        return skills.stream()
                .anyMatch(skill -> skill.toLowerCase(Locale.ROOT).equals(normalizedTarget));
    }

    private boolean containsIgnoreCase(String text, String fragment) {
        return text != null
                && fragment != null
                && text.toLowerCase(Locale.ROOT).contains(fragment.toLowerCase(Locale.ROOT));
    }

    private boolean containsAny(String text, String... keywords) {
        if (text == null) {
            return false;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (String keyword : keywords) {
            if (lower.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
