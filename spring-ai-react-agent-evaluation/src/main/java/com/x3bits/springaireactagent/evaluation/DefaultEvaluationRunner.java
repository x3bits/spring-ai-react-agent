package com.x3bits.springaireactagent.evaluation;

import com.x3bits.springaireactagent.core.ReActAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class DefaultEvaluationRunner implements EvaluationRunner {

    private static final Logger log = LoggerFactory.getLogger(DefaultEvaluationRunner.class);

    private final Executor executor = Executors.newVirtualThreadPerTaskExecutor();


    @Override
    public Flux<CaseResult> run(ReActAgent reActAgent, List<Case> cases) {
        CaseRunner caseRunner = new DefaultCaseRunner();

        return Flux.create(sink -> executor.execute(() ->  {
            for (Case testCase : cases) {
                try {
                    log.info("Running case: {}", testCase.name());
                    CaseResult result = caseRunner.run(reActAgent, testCase);
                    sink.next(result);
                } catch (Exception e) {
                    log.info("Running case exception: {}", testCase.name(), e);
                    CaseResult errorResult = new CaseResult(
                            CaseResultType.EXCEPTION,
                            "Unexpected error running case '" + testCase.name() + "': " + e.getMessage(),
                            List.of()
                    );
                    sink.next(errorResult);
                }
            }
            sink.complete();
        }));

    }

}