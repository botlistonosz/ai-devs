package dev.aidevs.agent.modules.s1e3;

import dev.aidevs.agent.model.ChatResponseDTO;
import dev.aidevs.agent.service.LlmOrchestratorService;
import dev.aidevs.agent.service.ToolRegistryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/s1e3")
public class S1E3Controller {

    private static final Logger logger = LoggerFactory.getLogger(S1E3Controller.class);
    private final LlmOrchestratorService llmOrchestratorService;
    private final ToolRegistryService toolRegistryService;

    public S1E3Controller(LlmOrchestratorService llmOrchestratorService, ToolRegistryService toolRegistryService) {
        this.llmOrchestratorService = llmOrchestratorService;
        this.toolRegistryService = toolRegistryService;
    }

    @PostMapping("/operator")
    public Map<String, String> operatorChat(@RequestBody Map<String, String> request) {
        String sessionId = request.get("sessionID");
        String msg = request.get("msg");

        if (sessionId == null || msg == null) {
            logger.warn("Received invalid operator request: {}", request);
            return Map.of("msg", "Error: sessionID and msg are required.");
        }

        logger.info("Operator message [session: {}]: {}", sessionId, msg);

        // Process message via LLM orchestrator
        ChatResponseDTO response = llmOrchestratorService.processUserMessage(sessionId, msg);

        // Auto-execute tools if the LLM requests them
        while ("TOOL_CALL".equals(response.type()) && response.toolCalls() != null && !response.toolCalls().isEmpty()) {
            logger.info("Auto-executing {} tools for session: {}", response.toolCalls().size(), sessionId);
            
            List<org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse> toolResponses = new ArrayList<>();
            
            for (dev.aidevs.agent.model.ToolCallRequest toolCall : response.toolCalls()) {
                com.fasterxml.jackson.databind.JsonNode toolResult = toolRegistryService.executeTool(toolCall.functionName(), toolCall.arguments());
                toolResponses.add(new org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse(toolCall.callId(), toolCall.functionName(), toolResult.toString()));
            }
            
            response = llmOrchestratorService.handleToolApprovals(sessionId, toolResponses);
        }
        
        String answer = response.textContent() != null ? response.textContent() : "Processing...";
        
        return Map.of("msg", answer);
    }
}
