package com.x3bits.springaireactagent.evaluation.action;


import java.util.Map;

public interface ActionSelector {
    Action select(String type);

    static Builder builder() {
        return new DefaultActionSelector.Builder();
    }

    interface Builder {
        default Builder addPrebuiltActions() {
            return addActions(PrebuiltActions.ACTIONS);
        }

        Builder addAction(String type, Action action);

        Builder addActions(Map<String, Action> actions);

        ActionSelector build();
    }
}
