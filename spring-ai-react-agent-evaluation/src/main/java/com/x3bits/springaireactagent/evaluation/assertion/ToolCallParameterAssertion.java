package com.x3bits.springaireactagent.evaluation.assertion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.x3bits.springaireactagent.core.event.ReActAgentEvent;
import com.x3bits.springaireactagent.evaluation.CaseContext;
import com.x3bits.springaireactagent.evaluation.utils.ReActAgentEventUtils;
import org.springframework.ai.chat.messages.AssistantMessage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ToolCallParameterAssertion implements Assertion {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public AssertionResult runAssert(List<ReActAgentEvent> events, Map<String, Object> parameters, CaseContext context) {
        Object toolNameObject = parameters.get("toolName");
        if (toolNameObject == null) {
            throw new IllegalArgumentException("toolName is required");
        }
        String toolName = toolNameObject.toString();
        Object toolParametersObject = parameters.get("toolParameters");
        Object positionObject = parameters.get("position");
        // position为负时，表示是倒数第几条。默认-1表示最后一条
        int position = positionObject == null ? -1 : Integer.parseInt(positionObject.toString());

        Map<String, Object> expectedParameters = (Map<String, Object>) toolParametersObject;
        List<AssistantMessage.ToolCall> toolCalls = extractToolCall(events, toolName, position);
        if (toolCalls.isEmpty()) {
            return new AssertionResult(false, "No tool call found for " + toolName);
        }
        if (position >= toolCalls.size() || -position > toolCalls.size()) {
            return new AssertionResult(false, "There are only " + toolCalls.size() + " tool calls for " + toolName + ", but position is " + position);
        }
        AssistantMessage.ToolCall toolCall = position >= 0 ? toolCalls.get(position) : toolCalls.get(toolCalls.size() + position);
        return assertToolCallParameter(toolCall, expectedParameters);
    }

    private AssertionResult assertToolCallParameter(AssistantMessage.ToolCall toolCall, Map<String, Object> toolParameters) {
        String arguments = toolCall.arguments();

        try {
            // 将arguments JSON字符串反序列化为Map<String, Object>
            Map<String, Object> argumentsMap = OBJECT_MAPPER.readValue(arguments, new TypeReference<Map<String, Object>>() {
            });

            // 将argumentsMap的每个value转换为String
            Map<String, String> argumentsStringMap = new HashMap<>();
            for (Map.Entry<String, Object> entry : argumentsMap.entrySet()) {
                argumentsStringMap.put(entry.getKey(), entry.getValue() == null ? null : entry.getValue().toString());
            }

            // 将toolParameters的每个value转换为String
            Map<String, String> toolParametersStringMap = new HashMap<>();
            for (Map.Entry<String, Object> entry : toolParameters.entrySet()) {
                toolParametersStringMap.put(entry.getKey(), entry.getValue() == null ? null : entry.getValue().toString());
            }

            // 比较两个Map是否完全相等
            if (argumentsStringMap.equals(toolParametersStringMap)) {
                return AssertionResult.ofSuccess();
            } else {
                return new AssertionResult(false,
                        String.format("Tool call parameters do not match. Expected: %s, Actual: %s",
                                OBJECT_MAPPER.writeValueAsString(toolParametersStringMap),
                                OBJECT_MAPPER.writeValueAsString(argumentsStringMap)));
            }

        } catch (JsonProcessingException e) {
            return new AssertionResult(false, "Failed to parse tool call arguments as JSON: " + e.getMessage());
        }
    }

    // 获取需要验证参数的toolCall
    private List<AssistantMessage.ToolCall> extractToolCall(List<ReActAgentEvent> events, String toolName, int position) {
        return ReActAgentEventUtils.extractMessagesFromEvents(events)
                .stream()
                .filter(AssistantMessage.class::isInstance)
                .map(AssistantMessage.class::cast)
                .map(AssistantMessage::getToolCalls)
                .flatMap(List::stream)
                .filter(toolCall -> toolCall.name().equals(toolName))
                .toList();

    }
}
