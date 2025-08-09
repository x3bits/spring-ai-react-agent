package com.x3bits.springaireactagent.evaluation.action;

import java.util.Map;

public interface PrebuiltActions {
    Map<String, Action> ACTIONS = Map.of(
            "userMessage", new UserMessageAction()
    );
}
