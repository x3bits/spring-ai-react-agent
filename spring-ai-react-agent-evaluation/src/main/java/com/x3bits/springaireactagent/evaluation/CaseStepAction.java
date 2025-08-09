package com.x3bits.springaireactagent.evaluation;

import com.x3bits.springaireactagent.evaluation.action.Action;

import java.util.Map;

public record CaseStepAction(
        Action action,
        Map<String, Object> parameters
) {
}
