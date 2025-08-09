package com.x3bits.springaireactagent.evaluation.assertion;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class DefaultAssertionSelector implements AssertionSelector {
    private final Map<String, Assertion> typeToAssertionMap;

    public DefaultAssertionSelector(Map<String, Assertion> typeToAssertionMap) {
        this.typeToAssertionMap = typeToAssertionMap;
    }

    public Assertion select(String type) {
        return typeToAssertionMap.get(type);
    }

    public static class Builder implements AssertionSelector.Builder {
        private final Map<String, Assertion> typeToAssertionMap;

        public Builder() {
            this.typeToAssertionMap = new HashMap<>();
        }

        @Override
        public AssertionSelector.Builder addAssertion(String type, Assertion assertion) {
            this.typeToAssertionMap.put(type, assertion);
            return this;
        }

        @Override
        public AssertionSelector.Builder addAssertions(Map<String, Assertion> assertions) {
            this.typeToAssertionMap.putAll(assertions);
            return this;
        }

        @Override
        public AssertionSelector build() {
            return new DefaultAssertionSelector(Collections.unmodifiableMap(typeToAssertionMap));
        }
    }
}
