package com.x3bits.springaireactagent.evaluation;

import com.x3bits.springaireactagent.core.event.ReActAgentEvent;

import java.util.List;

public record CaseResult(
        CaseResultType type,
        String message,
        List<ReActAgentEvent> events
) {
}
