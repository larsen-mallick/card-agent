package com.demo.agent.tools;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Thin HTTP wrapper around every endpoint exposed by the card-details service.
 * Returns raw Object (parsed to Map by Jackson) so nodes decide what to keep.
 */
@Component
public class CardServiceClient {

    private final RestTemplate restTemplate;

    @Value("${card.service.base-url}")
    private String baseUrl;

    public CardServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Object getStatus(String cardNo) {
        return restTemplate.getForObject(baseUrl + "/" + cardNo + "/status", Object.class);
    }

    public Object getBalance(String cardNo) {
        return restTemplate.getForObject(baseUrl + "/" + cardNo + "/balance", Object.class);
    }

    public Object getLimits(String cardNo) {
        return restTemplate.getForObject(baseUrl + "/" + cardNo + "/limits", Object.class);
    }

    public Object getRewards(String cardNo) {
        return restTemplate.getForObject(baseUrl + "/" + cardNo + "/rewards", Object.class);
    }

    public Object getTransactions(String cardNo) {
        return restTemplate.getForObject(baseUrl + "/" + cardNo + "/transactions", Object.class);
    }

    public Object getStatements(String cardNo) {
        return restTemplate.getForObject(baseUrl + "/" + cardNo + "/statements", Object.class);
    }

    public Object getHealth(String cardNo) {
        return restTemplate.getForObject(baseUrl + "/" + cardNo + "/health", Object.class);
    }

    public Object getHighValueTransactions(String cardNo, double threshold, int lastN) {
        return restTemplate.getForObject(
                baseUrl + "/" + cardNo + "/high-value-transactions?threshold=" + threshold + "&lastN=" + lastN,
                Object.class);
    }

    public Object getNextBestAction(String cardNo) {
        return restTemplate.getForObject(baseUrl + "/" + cardNo + "/next-best-action", Object.class);
    }
}
