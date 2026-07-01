package com.hirelens.ai.summary;

import com.hirelens.ai.exception.EnrichmentValidationException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class CandidateJobSummaryValidator {

    private final Validator validator;

    public CandidateJobSummaryValidator(Validator validator) {
        this.validator = validator;
    }

    public CandidateJobSummaryResponse validate(CandidateJobSummaryResponse response) {
        Set<ConstraintViolation<CandidateJobSummaryResponse>> violations = validator.validate(response);
        if (!violations.isEmpty()) {
            String message =
                    violations.stream()
                            .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                            .collect(Collectors.joining("; "));
            throw new EnrichmentValidationException("Invalid candidate-job summary: " + message);
        }
        return response;
    }
}
