package com.x3bits.springaireactagent.evaluation.loader.meta;

import java.util.List;

public record CaseStepMeta (
        List<ActionMeta> actions,
        List<AssertionMeta> assertions
){
}
