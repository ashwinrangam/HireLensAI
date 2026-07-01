package com.hirelens.candidate.profile;

import com.hirelens.candidate.dto.ProfileCompletenessResponse;
import com.hirelens.candidate.dto.ProfileCompletenessSectionResponse;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ProfileCompletenessScorer {

    public ProfileCompletenessResponse score(ProfileCompletenessInput input) {
        Map<ProfileCompletenessSection, Boolean> completion = evaluateSections(input);
        List<ProfileCompletenessSectionResponse> sections = new ArrayList<>();
        List<String> missingSections = new ArrayList<>();
        int totalPercentage = 0;

        for (ProfileCompletenessSection section : ProfileCompletenessSection.values()) {
            boolean complete = completion.get(section);
            int earnedPoints = complete ? section.weight() : 0;
            totalPercentage += earnedPoints;

            if (!complete) {
                missingSections.add(section.label());
            }

            sections.add(
                    new ProfileCompletenessSectionResponse(
                            section.name(),
                            section.label(),
                            section.weight(),
                            complete,
                            earnedPoints,
                            complete ? null : missingHint(section)));
        }

        return new ProfileCompletenessResponse(totalPercentage, sections, missingSections);
    }

    private Map<ProfileCompletenessSection, Boolean> evaluateSections(ProfileCompletenessInput input) {
        Map<ProfileCompletenessSection, Boolean> completion = new EnumMap<>(ProfileCompletenessSection.class);
        completion.put(ProfileCompletenessSection.PROFILE_BASICS, hasProfileBasics(input));
        completion.put(ProfileCompletenessSection.RESUME_UPLOADED, input.hasParsedResume());
        completion.put(ProfileCompletenessSection.SKILLS, hasSkills(input));
        completion.put(ProfileCompletenessSection.EXPERIENCE, hasExperience(input));
        completion.put(ProfileCompletenessSection.EDUCATION, hasEducation(input));
        completion.put(ProfileCompletenessSection.PROJECTS, hasProjects(input));
        completion.put(
                ProfileCompletenessSection.AI_ENRICHMENT_REVIEWED, input.enrichmentReviewed());
        return completion;
    }

    private boolean hasProfileBasics(ProfileCompletenessInput input) {
        return isPresent(input.headline())
                && isPresent(input.location())
                && (isPresent(input.phone()) || isPresent(input.contactEmail()));
    }

    private boolean hasSkills(ProfileCompletenessInput input) {
        return input.skills() != null
                && input.skills().stream().anyMatch(this::isPresent)
                || input.hasEnrichmentSkills();
    }

    private boolean hasExperience(ProfileCompletenessInput input) {
        return isPresent(input.experienceSummary()) || input.hasEnrichmentExperience();
    }

    private boolean hasEducation(ProfileCompletenessInput input) {
        return ResumeContentSignals.containsEducationSignals(input.resumeText());
    }

    private boolean hasProjects(ProfileCompletenessInput input) {
        return ResumeContentSignals.containsProjectSignals(input.resumeText())
                || ResumeContentSignals.containsProjectSignals(input.experienceSummary());
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    private String missingHint(ProfileCompletenessSection section) {
        return switch (section) {
            case PROFILE_BASICS -> "Add headline, location, and contact details.";
            case RESUME_UPLOADED -> "Upload and parse a resume.";
            case SKILLS -> "Add skills to your profile or upload a resume for AI extraction.";
            case EXPERIENCE -> "Add an experience summary or upload a resume for AI extraction.";
            case EDUCATION -> "Include education details in your resume.";
            case PROJECTS -> "Include projects in your resume or experience summary.";
            case AI_ENRICHMENT_REVIEWED -> "Review and accept AI-enriched profile data.";
        };
    }
}
