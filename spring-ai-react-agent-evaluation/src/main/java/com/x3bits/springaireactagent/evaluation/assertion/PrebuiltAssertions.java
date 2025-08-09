package com.x3bits.springaireactagent.evaluation.assertion;

import java.util.Map;

public interface PrebuiltAssertions {
    Map<String, Assertion> ASSERTIONS = Map.of(
            "toolCallParameter", new ToolCallParameterAssertion(),
            "toolCallCount", new ToolCallCountAssertion()
    );
}
