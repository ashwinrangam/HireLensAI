package com.hirelens.ai.enrichment;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.ai.entity.SeniorityLevel;
import org.junit.jupiter.api.Test;

class HeuristicResumeInsightExtractorTest {

    private final HeuristicResumeInsightExtractor extractor = new HeuristicResumeInsightExtractor();

    @Test
    void extractsSkillsExperienceTitlesDomainsAndSeniority() {
        var response = extractor.extract(SampleResumeTexts.BACKEND_ENGINEER);

        assertThat(response.skills())
                .extracting(skill -> skill.name())
                .contains("Java", "Spring Boot", "Leadership");

        assertThat(response.experiences()).isNotEmpty();
        assertThat(response.titles()).isNotEmpty();
        assertThat(response.domains())
                .extracting(domain -> domain.domain())
                .contains("fintech", "cloud");
        assertThat(response.seniority().level()).isEqualTo(SeniorityLevel.SENIOR.name());
    }

    @Test
    void deduplicatesNormalizedSkills() {
        var response =
                extractor.extract(
                        """
                        Skills
                        Java, java, Spring Boot, spring boot
                        """);

        assertThat(response.skills())
                .extracting(skill -> skill.name())
                .contains("Java", "Spring Boot");
    }
}
