package com.hirelens.ai.enrichment;

import com.hirelens.ai.dto.EnrichmentExtractionResponse;
import com.hirelens.ai.exception.EnrichmentValidationException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class EnrichmentResponseValidator {

    private final Validator validator;

    public EnrichmentResponseValidator(Validator validator) {
        this.validator = validator;
    }

    public EnrichmentExtractionResponse validate(EnrichmentExtractionResponse response) {
        Set<ConstraintViolation<EnrichmentExtractionResponse>> violations =
                validator.validate(response);
        if (!violations.isEmpty()) {
            String message =
                    violations.stream()
                            .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                            .collect(Collectors.joining("; "));
            throw new EnrichmentValidationException("Invalid enrichment response: " + message);
        }
        return response;
    }
}
