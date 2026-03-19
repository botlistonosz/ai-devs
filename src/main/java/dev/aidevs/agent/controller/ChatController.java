package dev.aidevs.agent.controller;

import com.fasterxml.jackson.databind.JsonNode;
import dev.aidevs.agent.model.ChatResponseDTO;
import dev.aidevs.agent.service.ChatSessionService;
import dev.aidevs.agent.service.LlmOrchestratorService;
import dev.aidevs.agent.service.ToolRegistryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class ChatController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    private final LlmOrchestratorService llmOrchestratorService;
    private final ToolRegistryService toolRegistryService;
    private final ChatSessionService chatSessionService;
    private final String taskName;

    private static final String DEFAULT_SESSION = "default-session";

    public ChatController(LlmOrchestratorService llmOrchestratorService, 
                          ToolRegistryService toolRegistryService,
                          ChatSessionService chatSessionService,
                          @Value("${agent.task-name:}") String taskName) {
        this.llmOrchestratorService = llmOrchestratorService;
        this.toolRegistryService = toolRegistryService;
        this.chatSessionService = chatSessionService;
        this.taskName = taskName;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponseDTO> chat(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        logger.info("Received user message: {}", message);
        return ResponseEntity.ok(llmOrchestratorService.processUserMessage(DEFAULT_SESSION, message));
    }

    @PostMapping("/chat/tool/approve")
    public ResponseEntity<ChatResponseDTO> approveTool(@RequestBody ToolApprovalRequest request) {
        logger.info("User APPROVED tool execution: {}", request.functionName());
        
        // 1. Actually execute the tool
        JsonNode toolResult = toolRegistryService.executeTool(request.functionName(), request.arguments());
        
        // 2. Feed the result back to the LLM
        return ResponseEntity.ok(llmOrchestratorService.handleToolApproval(DEFAULT_SESSION, request.callId(), request.functionName(), toolResult));
    }
    
    @PostMapping("/chat/tool/reject")
    public ResponseEntity<ChatResponseDTO> rejectTool(@RequestBody ToolApprovalRequest request) {
        logger.info("User REJECTED tool execution: {}", request.functionName());
        
        // Feed rejection back to LLM
        return ResponseEntity.ok(llmOrchestratorService.handleToolRejection(DEFAULT_SESSION, request.callId(), request.functionName()));
    }

    @PostMapping("/chat/reset")
    public ResponseEntity<Void> resetChat() {
        logger.info("Resetting chat session memory.");
        chatSessionService.clear(DEFAULT_SESSION);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/tools")
    public ResponseEntity<Set<String>> getAvailableTools() {
        return ResponseEntity.ok(toolRegistryService.getAvailableToolNames());
    }

    /** Returns the configured task name for the frontend to display. */
    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getConfig() {
        return ResponseEntity.ok(Map.of("taskName", taskName));
    }

    // DTO for incoming approval/rejection from UI
    public record ToolApprovalRequest(String callId, String functionName, JsonNode arguments) {}
}
