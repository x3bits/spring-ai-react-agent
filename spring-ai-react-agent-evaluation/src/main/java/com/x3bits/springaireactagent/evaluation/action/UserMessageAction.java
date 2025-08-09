package com.x3bits.springaireactagent.evaluation.action;

import com.x3bits.springaireactagent.core.ReActAgent;
import com.x3bits.springaireactagent.core.RunAgentOptions;
import com.x3bits.springaireactagent.core.event.ReActAgentEvent;
import com.x3bits.springaireactagent.evaluation.CaseContext;
import org.springframework.ai.chat.messages.UserMessage;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

public class UserMessageAction implements Action {
    @Override
    public List<ReActAgentEvent> run(ReActAgent reActAgent, Map<String, Object> parameters, CaseContext context) {
        Object messageObj = parameters.get("message");
        if (messageObj == null) {
            throw new IllegalArgumentException("no user message specified");
        }
        String message = messageObj.toString();
        Flux<ReActAgentEvent> eventFlux = reActAgent.run(RunAgentOptions.builder()
                .threadId(context.threadId())
                .newMessages(List.of(
                        UserMessage.builder().text(message).build()
                ))
                .build());
        return eventFlux.toStream().toList();
    }
}
