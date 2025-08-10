package com.x3bits.springaireactagent.web.controller;

import com.x3bits.springaireactagent.core.ReActAgent;
import com.x3bits.springaireactagent.core.event.LlmMessageEvent;
import com.x3bits.springaireactagent.core.event.ReActAgentEvent;
import com.x3bits.springaireactagent.evaluation.*;
import com.x3bits.springaireactagent.evaluation.action.ActionSelector;
import com.x3bits.springaireactagent.evaluation.assertion.AssertionSelector;
import com.x3bits.springaireactagent.evaluation.loader.YamlStringCaseListLoader;
import com.x3bits.springaireactagent.web.dto.EvaluationResult;
import com.x3bits.springaireactagent.web.dto.EvaluationRunRequest;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/springAiReactAgent/api")
public class EvaluationController {

    private final ApplicationContext applicationContext;

    private final AssertionSelector assertionSelector;

    private final ActionSelector actionSelector;

    @Autowired
    public EvaluationController(ApplicationContext applicationContext, AssertionSelector assertionSelector, ActionSelector actionSelector) {
        this.applicationContext = applicationContext;
        this.assertionSelector = assertionSelector;
        this.actionSelector = actionSelector;
    }

    /**
     * 运行评估
     * POST /evaluation/run
     */
    @PostMapping("/evaluation/run")
    public Flux<ServerSentEvent<EvaluationResult>> runEvaluation(@RequestBody EvaluationRunRequest request) {
        // 获取指定的ReActAgent
        ReActAgent reActAgent = getReActAgent(request.agentBeanName());

        // 解析YAML格式的测试用例
        YamlStringCaseListLoader loader = new YamlStringCaseListLoader(request.evaluationYaml(), actionSelector, assertionSelector);
        List<Case> cases = loader.load();

        // 运行评估
        EvaluationRunner evaluationRunner = new DefaultEvaluationRunner();

        return evaluationRunner.run(reActAgent, cases)
                .map(caseResult -> {
                    // 这里暂时留空，需要获取case name
                    return new EvaluationResult(
                            "", // 这里暂时留空，需要获取case name
                            caseResult.type().name(),
                            caseResult.message(),
                            convertEvents(caseResult.events())
                    );
                })
                .zipWith(Flux.fromIterable(cases))
                .map(tuple -> {
                    EvaluationResult result = tuple.getT1();
                    Case testCase = tuple.getT2();
                    return new EvaluationResult(
                            testCase.name(),
                            result.type(),
                            result.message(),
                            result.events()
                    );
                }).map(result -> ServerSentEvent.<EvaluationResult>builder()
                        .data(result)
                        .build()
                );
    }

    private List<Object> convertEvents(List<ReActAgentEvent> events) {
        return events.stream()
                .filter(LlmMessageEvent.class::isInstance)
                .map(event -> (LlmMessageEvent) event)
                .map(LlmMessageEvent::message)
                .filter(message -> message instanceof UserMessage || message instanceof AssistantMessage || message instanceof ToolResponseMessage)
                .map(this::convertLlmEvent)
                .toList();
    }

    private Object convertLlmEvent(Message message) {
        if (message instanceof UserMessage userMessage) {
            return Map.of(
                    "user",
                    Map.of(
                            "text", userMessage.getText()
                    )
            );
        }
        if (message instanceof AssistantMessage assistantMessage) {
            return Map.of("assistant", convertAssistantMessage(assistantMessage));
        }
        if (message instanceof ToolResponseMessage toolResponseMessage) {
            return Map.of(
                    "tool", toolResponseMessage.getResponses().stream()
                            .map(toolResponse -> Map.of(
                                    "id", toolResponse.id(),
                                    "name", toolResponse.name(),
                                    "data", toolResponse.responseData()))
                            .toList()
            );
        }
        throw new IllegalArgumentException("Unsupported message type " + message.getClass().getName());
    }

    private Object convertAssistantMessage(AssistantMessage assistantMessage) {
        Map<String, Object> result = new HashMap<>();
        if (assistantMessage.getText() != null) {
            result.put("text", assistantMessage.getText());
        }
        if (assistantMessage.hasToolCalls()) {
            result.put("toolCalls", assistantMessage.getToolCalls().stream().map(
                    toolCall -> Map.of(
                            "id", toolCall.id(),
                            "name", toolCall.name(),
                            "args", toolCall.arguments()
                    )
            ));
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * 获取指定名称的ReActAgent Bean
     *
     * @param agentBeanName Bean名称，如果为null则获取默认的ReActAgent
     * @return ReActAgent实例
     * @throws IllegalArgumentException 如果指定的Bean不存在或不是ReActAgent类型
     */
    private ReActAgent getReActAgent(String agentBeanName) {
        if (agentBeanName == null || agentBeanName.trim().isEmpty()) {
            // 如果没有指定Bean名称，尝试获取默认的ReActAgent
            Map<String, ReActAgent> agents = applicationContext.getBeansOfType(ReActAgent.class);
            if (agents.isEmpty()) {
                throw new IllegalStateException("No ReActAgent beans found in the application context");
            }
            if (agents.size() == 1) {
                return agents.values().iterator().next();
            }
            // 如果有多个Bean，尝试获取名为"reActAgent"的Bean
            ReActAgent defaultAgent = agents.get("reActAgent");
            if (defaultAgent != null) {
                return defaultAgent;
            }
            throw new IllegalArgumentException("Multiple ReActAgent beans found, please specify agentBeanName. Available beans: " + agents.keySet());
        }

        try {
            Object bean = applicationContext.getBean(agentBeanName);
            if (!(bean instanceof ReActAgent)) {
                throw new IllegalArgumentException("Bean '" + agentBeanName + "' is not a ReActAgent instance");
            }
            return (ReActAgent) bean;
        } catch (Exception e) {
            throw new IllegalArgumentException("ReActAgent bean '" + agentBeanName + "' not found", e);
        }
    }
}