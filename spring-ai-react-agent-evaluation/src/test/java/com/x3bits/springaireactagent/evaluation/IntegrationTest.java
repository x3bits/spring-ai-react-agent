package com.x3bits.springaireactagent.evaluation;

import com.x3bits.springaireactagent.core.ReActAgent;
import com.x3bits.springaireactagent.core.memory.BranchMessageSaver;
import com.x3bits.springaireactagent.core.memory.MemoryBranchMessageSaver;
import com.x3bits.springaireactagent.evaluation.loader.YamlStringCaseListLoader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.tool.annotation.Tool;

import java.util.List;

@Tag("integration") // 标记为集成测试，默认不执行
public class IntegrationTest {

    static class Calculator {

        @Tool(description = "计算两数之和")
        public int add(int a, int b) {
            return a + b;
        }

    }

    @Test
    void calculatorReactAgentIntegrationTest() {
        // 创建计算器ReactAgent
        ReActAgent reActAgent = createCalculatorReActAgent();
        // 运行评估
        EvaluationRunner evaluationRunner = new DefaultEvaluationRunner();
        List<Case> cases = new YamlStringCaseListLoader(loadEvaluationYaml()).load();
        List<CaseResult> results = evaluationRunner.run(reActAgent, cases).toStream().toList();
        // 验证结果
        Assertions.assertEquals(1, results.size());
        CaseResult result = results.get(0);
        Assertions.assertEquals(CaseResultType.RIGHT, result.type());
        System.out.println("测试结果: " + result);
    }

    private String loadEvaluationYaml() {
        return """
                - name: "计算器Agent评测"
                  description: "测试计算器Agent的基本功能：问候和计算"
                  steps:
                    - actions:
                        - type: "userMessage"
                          parameters:
                            message: "你好"
                      assertions:
                        - type: "toolCallCount"
                          parameters:
                            count: 0
                    - actions:
                        - type: "userMessage"
                          parameters:
                            message: "请计算123 + 456"
                      assertions:
                        - type: "toolCallCount"
                          parameters:
                            toolName: "add"
                            count: 1
                        - type: "toolCallParameter"
                          parameters:
                            toolName: "add"
                            toolParameters:
                              a: 123
                              b: 456
                """;
    }

    // 创建计算器ReactAgent实例
    private ReActAgent createCalculatorReActAgent() {
        ChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(
                        OpenAiApi.builder()
                                .apiKey(System.getenv("OPENAI_API_KEY"))
                                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode")
                                .build())
                .defaultOptions(
                        OpenAiChatOptions.builder()
                                .model("qwen-plus")
                                .build())
                .build();
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultTools(new Calculator())
                .build();
        BranchMessageSaver messageSaver = new MemoryBranchMessageSaver();
        return ReActAgent.builder(chatClient)
                .messageSaver(messageSaver)
                .systemPrompt("你是一个整数加法计算器，你使用工具add计算两数之和。")
                .build();
    }

}
