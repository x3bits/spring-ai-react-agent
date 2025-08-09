package com.x3bits.springaireactagent.evaluation;

import com.x3bits.springaireactagent.core.ReActAgent;

public interface CaseRunner {
    CaseResult run(ReActAgent reActAgent, Case theCase);
}
