package com.hirelens.ai.summary;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CandidateJobSummaryClient {

    private static final Logger log = LoggerFactory.getLogger(CandidateJobSummaryClient.class);

    private final CandidateJobSummaryGenerator summaryGenerator;
    private final CandidateJobSummaryValidator responseValidator;

    public CandidateJobSummaryClient(
            CandidateJobSummaryGenerator summaryGenerator,
            CandidateJobSummaryValidator responseValidator) {
        this.summaryGenerator = summaryGenerator;
        this.responseValidator = responseValidator;
    }

    public CandidateJobSummaryResponse generateSummary(CandidateJobSummaryInput input) {
        String prompt = CandidateJobSummaryPromptTemplate.buildEvaluationPrompt(input);
        log.debug("Generated candidate-job summary prompt with {} characters", prompt.length());

        CandidateJobSummaryResponse response = summaryGenerator.generate(input);
        return responseValidator.validate(response);
    }
}
