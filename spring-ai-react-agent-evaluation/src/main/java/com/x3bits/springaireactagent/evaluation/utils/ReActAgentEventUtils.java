package com.x3bits.springaireactagent.evaluation.utils;

import com.x3bits.springaireactagent.core.event.LlmMessageEvent;
import com.x3bits.springaireactagent.core.event.ReActAgentEvent;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

public class ReActAgentEventUtils {
    public static List<Message> extractMessagesFromEvents(List<ReActAgentEvent> reActAgentEvents) {
        return reActAgentEvents.stream()
                .filter(LlmMessageEvent.class::isInstance)
                .map(reActAgentEvent -> ((LlmMessageEvent) reActAgentEvent).message())
                .toList();
    }
}
