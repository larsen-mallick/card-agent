package com.demo.agent.nodes;

import com.demo.agent.state.CardSupportState;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Final node in the graph.
 * Uses the LLM to produce a clear, conversational answer grounded in the facts
 * that AnalystNode fetched from the card-details service.
 */
@Component
public class ResponseNode implements NodeAction<CardSupportState> {

    private final ChatClient chatClient;

    public ResponseNode(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public Map<String, Object> apply(CardSupportState state) throws Exception {
        String prompt = """
                You are a helpful and friendly card support assistant.

                The user sent this request: "%s"
                The detected intent is: %s

                Here is the account data gathered to answer the request:
                %s

                Instructions:
                - Answer the user's request directly and clearly.
                - Use plain English. Keep it concise (2–5 sentences).
                - Refer to specific numbers from the account data where relevant.
                - Do NOT expose internal field names or JSON keys.
                - Do NOT make up data that is not present.
                """.formatted(
                state.userMessage(),
                state.intent(),
                state.facts());

        String answer = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return Map.of("finalAnswer", answer == null ? "I was unable to generate a response. Please try again." : answer);
    }
}
