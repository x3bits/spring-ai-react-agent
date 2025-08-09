package com.x3bits.springaireactagent.evaluation;

import com.x3bits.springaireactagent.core.ReActAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

public class DefaultEvaluationRunner implements EvaluationRunner {

    private static final Logger log = LoggerFactory.getLogger(DefaultEvaluationRunner.class);

    @Override
    public Flux<CaseResult> run(ReActAgent reActAgent, List<Case> cases) {
        CaseRunner caseRunner = new DefaultCaseRunner();

        return Flux.fromIterable(cases)
                .flatMap(testCase -> {
                    try {
                        log.info("Running case: {}", testCase.name());
                        CaseResult result = caseRunner.run(reActAgent, testCase);
                        return Mono.just(result);
                    } catch (Exception e) {
                        CaseResult errorResult = new CaseResult(
                                CaseResultType.EXCEPTION,
                                "Unexpected error running case '" + testCase.name() + "': " + e.getMessage(),
                                List.of()
                        );
                        return Mono.just(errorResult);
                    }
                });
    }

}