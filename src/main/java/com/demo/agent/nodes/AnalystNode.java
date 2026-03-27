package com.demo.agent.nodes;

import com.demo.agent.state.CardSupportState;
import com.demo.agent.tools.CardServiceClient;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Second node in the graph.
 * Fetches relevant data from the card-details service based on the classified intent.
 * Populates the "facts" key in state, which the ResponseNode will use to answer.
 */
@Component
public class AnalystNode implements NodeAction<CardSupportState> {

    private final CardServiceClient cardServiceClient;

    public AnalystNode(CardServiceClient cardServiceClient) {
        this.cardServiceClient = cardServiceClient;
    }

    @Override
    public Map<String, Object> apply(CardSupportState state) throws Exception {
        String cardNo = state.cardNo();
        String intent = state.intent();
        Map<String, Object> facts = new HashMap<>();

        // Always fetch the composite health snapshot
        facts.put("health", cardServiceClient.getHealth(cardNo));
        facts.put("nextBestAction", cardServiceClient.getNextBestAction(cardNo));

        // Enrich with intent-specific data
        switch (intent) {
            case "BALANCE_QUERY" -> {
                facts.put("balance", cardServiceClient.getBalance(cardNo));
                facts.put("limits", cardServiceClient.getLimits(cardNo));
            }
            case "TRANSACTION_REVIEW" -> {
                facts.put("transactions", cardServiceClient.getTransactions(cardNo));
                facts.put("highValueTransactions", cardServiceClient.getHighValueTransactions(cardNo, 500.0, 10));
            }
            case "PAYMENT_INFO" -> {
                facts.put("statements", cardServiceClient.getStatements(cardNo));
                facts.put("balance", cardServiceClient.getBalance(cardNo));
            }
            case "CREDIT_EXPLANATION" -> {
                facts.put("limits", cardServiceClient.getLimits(cardNo));
                facts.put("balance", cardServiceClient.getBalance(cardNo));
            }
            default -> {
                // GENERAL – health + next-best-action already fetched above
            }
        }

        return Map.of("facts", facts);
    }
}
