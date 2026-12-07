package com.tui.qa.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;

public record AssessmentData(String username, String password, String birthDateDigits, String birthDateDisplay,
                             String requiredError, String allFirstName, String allFirstPrice, String hotelsFirstName,
                             String holidaysFirstName, String holidaysFirstPrice, String holidaysSecondName) {
    public static final AssessmentData FIXTURE = load();

    private static AssessmentData load() {
        try (var input = AssessmentData.class.getResourceAsStream("/test-data/assessment.json")) {
            var mapper = new ObjectMapper()
                    .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                    .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES);
            return mapper.readValue(input, AssessmentData.class);
        } catch (IOException error) {
            throw new IllegalStateException("Cannot read the synthetic assessment fixture", error);
        }
    }
}
