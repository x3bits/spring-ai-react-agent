package com.x3bits.springaireactagent.evaluation.loader.meta;

import java.util.List;

public record CaseMeta (
        String name,
        String description,
        List<CaseStepMeta> steps
)    {
}
