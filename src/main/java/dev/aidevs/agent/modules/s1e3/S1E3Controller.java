package dev.aidevs.agent.modules.s1e3;

import dev.aidevs.agent.model.ChatResponseDTO;
import dev.aidevs.agent.service.LlmOrchestratorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/s1e3")
public class S1E3Controller {

    private static final Logger logger = LoggerFactory.getLogger(S1E3Controller.class);
    private final LlmOrchestratorService llmOrchestratorService;

    public S1E3Controller(LlmOrchestratorService llmOrchestratorService) {
        this.llmOrchestratorService = llmOrchestratorService;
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

        // Note: In S1E3 operator task, we usually expect a direct text answer.
        // If the LLM returns a tool call, we might need to handle it or the task 
        // might imply the LLM should answer directly once tools are done.
        // For this specific endpoint, we return the text content.
        
        String answer = response.textContent() != null ? response.textContent() : "Processing...";
        
        return Map.of("msg", answer);
    }
}
