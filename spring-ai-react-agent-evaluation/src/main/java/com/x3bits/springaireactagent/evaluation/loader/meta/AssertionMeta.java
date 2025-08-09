package com.x3bits.springaireactagent.evaluation.loader.meta;

import java.util.Map;

public record AssertionMeta(
        String type,
        Map<String, Object> parameters
){

}
