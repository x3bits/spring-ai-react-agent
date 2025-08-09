package com.x3bits.springaireactagent.evaluation;

import com.x3bits.springaireactagent.core.ReActAgent;
import reactor.core.publisher.Flux;

import java.util.List;

public interface EvaluationRunner {
    Flux<CaseResult> run(ReActAgent reActAgent, List<Case> cases);
}