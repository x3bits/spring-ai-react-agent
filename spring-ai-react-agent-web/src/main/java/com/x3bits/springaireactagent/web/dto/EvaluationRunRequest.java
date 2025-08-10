package com.x3bits.springaireactagent.web.dto;

public record EvaluationRunRequest(
        String agentBeanName,
        String evaluationYaml
) {
}