package com.demo.agent.nodes;

import com.demo.agent.state.CardSupportState;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * First node in the graph.
 * Calls the LLM to classify the raw user message into one of the supported intents.
 * No keyword matching – the LLM decides.
 */
@Component
public class IntakeNode implements NodeAction<CardSupportState> {

    private static final Set<String> VALID_INTENTS = Set.of(
            "CREDIT_EXPLANATION", "BALANCE_QUERY", "TRANSACTION_REVIEW", "PAYMENT_INFO", "GENERAL");

    private final ChatClient chatClient;

    public IntakeNode(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public Map<String, Object> apply(CardSupportState state) throws Exception {
        String userMessage = state.userMessage();

        String prompt = """
                Classify the following card support request into exactly one of these intents:
                CREDIT_EXPLANATION, BALANCE_QUERY, TRANSACTION_REVIEW, PAYMENT_INFO, GENERAL

                Rules:
                - CREDIT_EXPLANATION: user asks how credit works, utilisation, interest, credit score impact
                - BALANCE_QUERY: user asks about current balance, available credit or spending power
                - TRANSACTION_REVIEW: user asks to review, list or dispute recent transactions
                - PAYMENT_INFO: user asks about minimum due, payment date, how to pay, or statements
                - GENERAL: anything that does not fit the above

                Respond with ONLY the intent label — no explanation, no punctuation.

                Request: %s
                """.formatted(userMessage);

        String raw = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        String intent = raw == null ? "GENERAL" : raw.trim().toUpperCase();

        if (!VALID_INTENTS.contains(intent)) {
            intent = "GENERAL";
        }

        return Map.of("intent", intent);
    }
}
