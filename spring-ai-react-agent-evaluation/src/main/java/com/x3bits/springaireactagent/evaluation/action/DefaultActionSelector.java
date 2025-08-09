package com.x3bits.springaireactagent.evaluation.action;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class DefaultActionSelector implements ActionSelector {
    private final Map<String, Action> typeToActionMap;

    public DefaultActionSelector(Map<String, Action> typeToActionMap) {
        this.typeToActionMap = typeToActionMap;
    }

    public Action select(String type) {
        return typeToActionMap.get(type);
    }

    public static class Builder implements ActionSelector.Builder {
        private final Map<String, Action> typeToActionMap;

        public Builder() {
            this.typeToActionMap = new HashMap<>();
        }

        @Override
        public ActionSelector.Builder addAction(String type, Action action) {
            this.typeToActionMap.put(type, action);
            return this;
        }

        @Override
        public ActionSelector.Builder addActions(Map<String, Action> actions) {
            this.typeToActionMap.putAll(actions);
            return this;
        }

        @Override
        public ActionSelector build() {
            return new DefaultActionSelector(Collections.unmodifiableMap(typeToActionMap));
        }
    }
}
