package com.x3bits.springaireactagent.evaluation.action;

import com.x3bits.springaireactagent.core.ReActAgent;
import com.x3bits.springaireactagent.core.event.ReActAgentEvent;
import com.x3bits.springaireactagent.evaluation.CaseContext;

import java.util.List;
import java.util.Map;

public interface Action {
    List<ReActAgentEvent> run(ReActAgent reActAgent, Map<String, Object> parameters, CaseContext context);
}
