package com.x3bits.springaireactagent.web.dto;

import java.util.List;

public record EvaluationResult(
        String caseName,
        String type,
        String message,
        List<Object> events
) {
}