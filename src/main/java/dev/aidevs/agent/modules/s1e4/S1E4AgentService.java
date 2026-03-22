package dev.aidevs.agent.modules.s1e4;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.aidevs.agent.model.ChatResponseDTO;
import dev.aidevs.agent.service.LlmOrchestratorService;
import dev.aidevs.agent.service.ToolRegistryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


@Service
public class S1E4AgentService {
    private static final Logger logger = LoggerFactory.getLogger(S1E4AgentService.class);

    private final LlmOrchestratorService llmOrchestratorService;
    private final ToolRegistryService toolRegistryService;
    private final dev.aidevs.agent.service.ChatSessionService chatSessionService;
    private String systemPrompt;

    public S1E4AgentService(LlmOrchestratorService llmOrchestratorService, 
                            ToolRegistryService toolRegistryService,
                            dev.aidevs.agent.service.ChatSessionService chatSessionService,
                            @Value("${agent.s1e4-system-prompt:modules/s1e4/prompts/system_prompt.txt}") String promptPath) {
        this.llmOrchestratorService = llmOrchestratorService;
        this.toolRegistryService = toolRegistryService;
        this.chatSessionService = chatSessionService;
        
        try {
            ClassPathResource resource = new ClassPathResource(promptPath);
            try (Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                this.systemPrompt = FileCopyUtils.copyToString(reader);
            }
        } catch (Exception e) {
            logger.error("Failed to load S1E4 system prompt from {}", promptPath, e);
            this.systemPrompt = "You are an AI assisting with SPK declarations. Use tools to fill and submit.";
        }
    }

    public ChatResponseDTO processDeclaration(String userText) {
        String sessionId = "default-session";
        logger.info("Starting S1E4 declaration process for session: {}", sessionId);

        // Inject specific system prompt for this session
        if (chatSessionService.getMessages(sessionId).isEmpty()) {
            chatSessionService.addMessage(sessionId, new SystemMessage(systemPrompt));
        }

        // Start agent loop
        ChatResponseDTO response = llmOrchestratorService.processUserMessage(sessionId, userText);

        // Auto-run loop
        while ("TOOL_CALL".equals(response.type()) && response.toolCalls() != null && !response.toolCalls().isEmpty()) {
            List<org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse> toolResponses = new ArrayList<>();

            for (dev.aidevs.agent.model.ToolCallRequest toolCall : response.toolCalls()) {
                JsonNode toolResult = toolRegistryService.executeTool(toolCall.functionName(), toolCall.arguments());
                toolResponses.add(new org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse(toolCall.callId(), toolCall.functionName(), toolResult.toString()));
            }

            response = llmOrchestratorService.handleToolApprovals(sessionId, toolResponses);
            
            // Loop break condition handled by LlmOrchestratorService max iterations
        }

        return response;
    }
}
