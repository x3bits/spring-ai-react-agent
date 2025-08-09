package com.x3bits.springaireactagent.evaluation;

import java.util.List;

public record Case(
        String name,
        String description,
        List<CaseStep> steps,
        List<String> tags
) {
    public Case(String name, String description, List<CaseStep> steps) {
        this(name, description, steps, List.of());
    }
}
