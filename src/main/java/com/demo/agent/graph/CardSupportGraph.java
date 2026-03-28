package com.demo.agent.graph;

import com.demo.agent.nodes.AnalystNode;
import com.demo.agent.nodes.IntakeNode;
import com.demo.agent.nodes.ResponseNode;
import com.demo.agent.state.CardSupportState;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphRepresentation;
import org.bsc.langgraph4j.StateGraph;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

/**
 * Wires the three-node card-support graph:
 *
 *   START → intake (LLM intent classification)
 *         → analyst (fetch card data from service)
 *         → response (LLM answer generation)
 *         → END
 */
@Configuration
public class CardSupportGraph {

    @Bean
    public StateGraph<CardSupportState> stateGraph(
            IntakeNode intakeNode,
            AnalystNode analystNode,
            ResponseNode responseNode) throws Exception {

        return new StateGraph<>(CardSupportState.SCHEMA, CardSupportState::new)
                .addNode("intake",   node_async(intakeNode))
                .addNode("analyst",  node_async(analystNode))
                .addNode("response", node_async(responseNode))
                .addEdge(START,      "intake")
                .addEdge("intake",   "analyst")
                .addEdge("analyst",  "response")
                .addEdge("response", END);
    }

    @Bean
    public CompiledGraph<CardSupportState> compiledGraph(StateGraph<CardSupportState> stateGraph) throws Exception {
        return stateGraph.compile();
    }

    @Bean
    public String graphMermaid(CompiledGraph<CardSupportState> compiledGraph) throws Exception {
        return compiledGraph
                .getGraph(GraphRepresentation.Type.MERMAID, "Card Support Graph", false)
                .content();
    }
}
