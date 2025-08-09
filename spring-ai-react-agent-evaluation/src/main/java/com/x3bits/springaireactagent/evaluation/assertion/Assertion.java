package com.x3bits.springaireactagent.evaluation.assertion;

import com.x3bits.springaireactagent.core.event.ReActAgentEvent;
import com.x3bits.springaireactagent.evaluation.CaseContext;

import java.util.List;
import java.util.Map;

public interface Assertion {
    AssertionResult runAssert(List<ReActAgentEvent> events, Map<String, Object> parameters, CaseContext context);
}
