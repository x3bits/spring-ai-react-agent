package com.x3bits.springaireactagent.evaluation.assertion;

public record AssertionResult(
        boolean success,
        String message
) {
    public static AssertionResult ofSuccess() {
        return new AssertionResult(true, null);
    }
}
