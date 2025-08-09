package com.x3bits.springaireactagent.evaluation.assertion;

import com.x3bits.springaireactagent.core.event.ReActAgentEvent;
import com.x3bits.springaireactagent.evaluation.CaseContext;
import com.x3bits.springaireactagent.evaluation.utils.ReActAgentEventUtils;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;

import java.util.List;
import java.util.Map;

public class ToolCallCountAssertion implements Assertion {
    @Override
    public AssertionResult runAssert(List<ReActAgentEvent> events, Map<String, Object> parameters, CaseContext context) {
        Object countObject = parameters.get("count");
        if (countObject == null) {
            throw new IllegalArgumentException("count is required");
        }
        int count = Integer.parseInt(countObject.toString());
        Object toolNameObject = parameters.get("toolName");
        String toolName = toolNameObject == null ? null : toolNameObject.toString();

        List<Message> messages = ReActAgentEventUtils.extractMessagesFromEvents(events);
        int toolCallCount = messages.stream()
                .filter(AssistantMessage.class::isInstance)
                .map(AssistantMessage.class::cast)
                .map(AssistantMessage::getToolCalls)
                .flatMap(List::stream)
                .filter(toolCall -> toolName == null || toolCall.name().equals(toolName))
                .toList()
                .size();
        if (toolCallCount == count) {
            return AssertionResult.ofSuccess();
        } else {
            return new AssertionResult(false, "Expected " + count + " tool calls, but got " + toolCallCount);
        }
    }
}
