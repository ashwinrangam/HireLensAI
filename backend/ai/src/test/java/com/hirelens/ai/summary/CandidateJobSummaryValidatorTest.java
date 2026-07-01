package com.hirelens.ai.summary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hirelens.ai.exception.EnrichmentValidationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import org.junit.jupiter.api.Test;

class CandidateJobSummaryValidatorTest {

    private final CandidateJobSummaryValidator validator =
            new CandidateJobSummaryValidator(Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void acceptsValidSummaryResponse() {
        CandidateJobSummaryResponse response = validResponse();

        assertThat(validator.validate(response)).isEqualTo(response);
    }

    @Test
    void rejectsFitScoreOutsideRange() {
        CandidateJobSummaryResponse response =
                new CandidateJobSummaryResponse(
                        150,
                        80,
                        70,
                        75,
                        60,
                        85,
                        List.of(
                                new CandidateJobSummaryResponse.SummaryStrengthItem(
                                        "SKILLS", "Java match", "Has Java experience.")),
                        List.of(
                                new CandidateJobSummaryResponse.SummaryGapItem(
                                        "SKILLS", "Missing Kafka", "Kafka not listed.")));

        assertThatThrownBy(() -> validator.validate(response))
                .isInstanceOf(EnrichmentValidationException.class)
                .hasMessageContaining("fitScore");
    }

    @Test
    void rejectsBlankStrengthFields() {
        CandidateJobSummaryResponse response =
                new CandidateJobSummaryResponse(
                        72,
                        80,
                        70,
                        75,
                        60,
                        85,
                        List.of(new CandidateJobSummaryResponse.SummaryStrengthItem(" ", "Title", "Explanation")),
                        List.of(
                                new CandidateJobSummaryResponse.SummaryGapItem(
                                        "PROFILE", "Gap", "Needs review.")));

        assertThatThrownBy(() -> validator.validate(response))
                .isInstanceOf(EnrichmentValidationException.class);
    }

    private CandidateJobSummaryResponse validResponse() {
        return new CandidateJobSummaryResponse(
                72,
                80,
                70,
                75,
                60,
                85,
                List.of(
                        new CandidateJobSummaryResponse.SummaryStrengthItem(
                                "SKILLS", "Java match", "Candidate lists Java.")),
                List.of(
                        new CandidateJobSummaryResponse.SummaryGapItem(
                                "SKILLS", "Missing Kafka", "Kafka not evidenced.")));
    }
}
