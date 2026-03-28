package com.demo.agent.web;

import com.demo.agent.state.CardSupportState;
import org.bsc.langgraph4j.CompiledGraph;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST entry point for the card-support agent.
 *
 * POST /agent/query?cardNo=123&userRequest=What+is+my+balance
 */
@RestController
@RequestMapping("/agent")
public class AgentController {

    private final CompiledGraph<CardSupportState> compiledGraph;
    private final String graphMermaid;

    public AgentController(CompiledGraph<CardSupportState> compiledGraph, String graphMermaid) {
        this.compiledGraph = compiledGraph;
        this.graphMermaid = graphMermaid;
    }

    @GetMapping(value = "/graph", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> graph() {
        return ResponseEntity.ok(graphMermaid);
    }

    @PostMapping("/query")
    public ResponseEntity<String> query(
            @RequestParam("cardNo") String cardNo,
            @RequestParam("userRequest") String userRequest) throws Exception {

        CardSupportState result = compiledGraph.invoke(
            Map.of("userMessage", userRequest, "cardNo", cardNo)).get();

        String answer = result != null ? result.finalAnswer() : "No response generated.";

        return ResponseEntity.ok(answer);
    }
}
