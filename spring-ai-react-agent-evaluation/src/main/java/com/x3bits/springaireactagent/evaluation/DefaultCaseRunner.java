package com.x3bits.springaireactagent.evaluation;

import com.x3bits.springaireactagent.core.ReActAgent;
import com.x3bits.springaireactagent.core.event.AssistantTextPartEvent;
import com.x3bits.springaireactagent.core.event.ReActAgentEvent;
import com.x3bits.springaireactagent.evaluation.assertion.AssertionResult;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DefaultCaseRunner implements CaseRunner {
    @Override
    public CaseResult run(ReActAgent reActAgent, Case theCase) {
        CaseContext context = new CaseContext(UUID.randomUUID().toString());
        List<ReActAgentEvent> outputEvents = new ArrayList<>();
        for (CaseStep step : theCase.steps()) {
            List<ReActAgentEvent> allEvents = new ArrayList<>();
            try {
                for (CaseStepAction action : step.actions()) {
                    List<ReActAgentEvent> events = action.action().run(reActAgent, action.parameters(), context);
                    allEvents.addAll(events);
                    outputEvents.addAll(filterOutputEvents(events));
                }
                for (CaseStepAssertion assertion : step.assertions()) {
                    AssertionResult result = assertion.assertion().runAssert(allEvents, assertion.parameters(), context);
                    if (!result.success()) {
                        return new CaseResult(CaseResultType.WRONG, result.message(), outputEvents);
                    }
                }
            } catch (Exception e) {
                return new CaseResult(CaseResultType.EXCEPTION, getExceptionMessageWithStackTrace(e), outputEvents);
            }
        }
        return new CaseResult(CaseResultType.RIGHT, null, outputEvents);
    }

    /**
     * 获取异常信息和堆栈跟踪的完整字符串
     *
     * @param e 异常对象
     * @return 包含异常消息和堆栈跟踪的字符串
     */
    private String getExceptionMessageWithStackTrace(Exception e) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        e.printStackTrace(printWriter);
        return e.getMessage() + "\n" + stringWriter;
    }

    private List<ReActAgentEvent> filterOutputEvents(List<ReActAgentEvent> events) {
        return events.stream().filter(event -> !(event instanceof AssistantTextPartEvent)).toList();
    }
}
