package com.x3bits.springaireactagent.evaluation;

import com.x3bits.springaireactagent.evaluation.assertion.Assertion;

import java.util.Map;

public record CaseStepAssertion(
        Assertion assertion,
        Map<String, Object> parameters
) {
}
