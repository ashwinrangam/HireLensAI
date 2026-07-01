package com.hirelens.candidate.profile;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProfileCompletenessScorerTest {

    private ProfileCompletenessScorer scorer;

    @BeforeEach
    void setUp() {
        scorer = new ProfileCompletenessScorer();
    }

    @Test
    void emptyProfileScoresZeroPercent() {
        var response = scorer.score(emptyInput());

        assertThat(response.totalPercentage()).isZero();
        assertThat(response.missingSections()).hasSize(ProfileCompletenessSection.values().length);
        assertThat(response.sections()).allMatch(section -> !section.complete());
    }

    @Test
    void profileBasicsEarnFifteenPercent() {
        var response =
                scorer.score(
                        new ProfileCompletenessInput(
                                "Backend Engineer",
                                "Remote",
                                "+1-555-0100",
                                null,
                                null,
                                List.of(),
                                false,
                                null,
                                false,
                                false,
                                false));

        assertThat(response.totalPercentage()).isEqualTo(15);
        assertThat(sectionComplete(response, ProfileCompletenessSection.PROFILE_BASICS)).isTrue();
        assertThat(response.missingSections()).doesNotContain("Profile basics");
    }

    @Test
    void parsedResumeAndSkillsIncreaseScore() {
        var response =
                scorer.score(
                        new ProfileCompletenessInput(
                                "Backend Engineer",
                                "Remote",
                                "+1-555-0100",
                                "alex@example.com",
                                "Built APIs",
                                List.of("Java", "Spring"),
                                true,
                                "Bachelor of Science in Computer Science from State University",
                                false,
                                false,
                                false));

        assertThat(response.totalPercentage()).isEqualTo(85);
        assertThat(sectionComplete(response, ProfileCompletenessSection.RESUME_UPLOADED)).isTrue();
        assertThat(sectionComplete(response, ProfileCompletenessSection.SKILLS)).isTrue();
        assertThat(sectionComplete(response, ProfileCompletenessSection.EXPERIENCE)).isTrue();
        assertThat(sectionComplete(response, ProfileCompletenessSection.EDUCATION)).isTrue();
        assertThat(sectionComplete(response, ProfileCompletenessSection.PROJECTS)).isTrue();
    }

    @Test
    void enrichmentExperienceAndReviewCompleteRemainingSections() {
        var response =
                scorer.score(
                        new ProfileCompletenessInput(
                                "Backend Engineer",
                                "Remote",
                                "+1-555-0100",
                                "alex@example.com",
                                null,
                                List.of(),
                                true,
                                "Bachelor of Science. Led payment platform project on GitHub",
                                true,
                                true,
                                true));

        assertThat(response.totalPercentage()).isEqualTo(100);
        assertThat(response.missingSections()).isEmpty();
        assertThat(sectionComplete(response, ProfileCompletenessSection.AI_ENRICHMENT_REVIEWED))
                .isTrue();
        assertThat(sectionComplete(response, ProfileCompletenessSection.PROJECTS)).isTrue();
    }

    @Test
    void scoreNeverExceedsOneHundredPercent() {
        var response =
                scorer.score(
                        new ProfileCompletenessInput(
                                "Backend Engineer",
                                "Remote",
                                "+1-555-0100",
                                "alex@example.com",
                                "Built APIs and led projects",
                                List.of("Java"),
                                true,
                                "Bachelor degree. GitHub project portfolio.",
                                true,
                                true,
                                true));

        assertThat(response.totalPercentage()).isLessThanOrEqualTo(100);
        assertThat(response.totalPercentage()).isEqualTo(100);
    }

    private static ProfileCompletenessInput emptyInput() {
        return new ProfileCompletenessInput(
                null, null, null, null, null, List.of(), false, null, false, false, false);
    }

    private static boolean sectionComplete(
            com.hirelens.candidate.dto.ProfileCompletenessResponse response,
            ProfileCompletenessSection section) {
        return response.sections().stream()
                .anyMatch(item -> item.section().equals(section.name()) && item.complete());
    }
}
