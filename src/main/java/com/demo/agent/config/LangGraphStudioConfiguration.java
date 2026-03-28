package com.demo.agent.config;

import com.demo.agent.state.CardSupportState;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.studio.LangGraphStudioServer;
import org.bsc.langgraph4j.studio.springboot.LangGraphStudioConfig;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Exposes the card-support graph in the LangGraph4j Studio web UI.
 *
 * Access the Studio at: http://localhost:8081/studio/index.html
 */
@Configuration
public class LangGraphStudioConfiguration extends LangGraphStudioConfig {

    private final StateGraph<CardSupportState> stateGraph;

    public LangGraphStudioConfiguration(StateGraph<CardSupportState> stateGraph) {
        this.stateGraph = stateGraph;
    }

    @Override
    public Map<String, LangGraphStudioServer.Instance> instanceMap() {
        var instance = LangGraphStudioServer.Instance.builder()
                .title("Card Support Graph")
                .graph(stateGraph)
                .addInputStringArg("userMessage", true)
                .addInputStringArg("cardNo", true)
                .build();

        return Map.of("card-support", instance);
    }
}