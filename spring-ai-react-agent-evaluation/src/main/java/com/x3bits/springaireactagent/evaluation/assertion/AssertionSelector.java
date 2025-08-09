package com.x3bits.springaireactagent.evaluation.assertion;

import java.util.Map;

public interface AssertionSelector {
    Assertion select(String type);

    static Builder builder() {
        return new DefaultAssertionSelector.Builder();
    }

    interface Builder {
        default Builder addPrebuiltAssertions() {
            return addAssertions(PrebuiltAssertions.ASSERTIONS);
        }

        Builder addAssertion(String type, Assertion assertion);

        Builder addAssertions(Map<String, Assertion> assertions);

        AssertionSelector build();
    }
}
