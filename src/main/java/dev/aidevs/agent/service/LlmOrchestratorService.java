package dev.aidevs.agent.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.aidevs.agent.model.ChatResponseDTO;
import dev.aidevs.agent.model.ToolCallRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LlmOrchestratorService {
    private static final Logger logger = LoggerFactory.getLogger(LlmOrchestratorService.class);

    private final ChatModel chatModel;
    private final ChatSessionService chatSessionService;
    private final ToolRegistryService toolRegistryService;
    private final ObjectMapper objectMapper;
    private final int maxIterations;
    private String systemPromptText;

    public LlmOrchestratorService(ChatModel chatModel,
            ChatSessionService chatSessionService,
            ToolRegistryService toolRegistryService,
            ObjectMapper objectMapper,
            @Value("${agent.system-prompt-path:prompts/system_prompt.txt}") String systemPromptPath,
            @Value("${agent.max-iterations:15}") int maxIterations) {
        this.chatModel = chatModel;
        this.chatSessionService = chatSessionService;
        this.toolRegistryService = toolRegistryService;
        this.objectMapper = objectMapper;
        this.maxIterations = maxIterations;
        loadSystemPrompt(systemPromptPath);
    }

    private void loadSystemPrompt(String path) {
        try {
            ClassPathResource resource = new ClassPathResource(path);
            try (Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                this.systemPromptText = FileCopyUtils.copyToString(reader);
            }
            logger.info("Loaded system prompt from: {} ({} chars)", path, systemPromptText.length());
        } catch (IOException e) {
            logger.error("Failed to load system prompt from '{}': {}", path, e.getMessage());
            this.systemPromptText = "You are a helpful assistant.";
        }
    }

    public ChatResponseDTO processUserMessage(String sessionId, String userText) {
        // Initialize system prompt if this is the first message for this session
        if (chatSessionService.getMessages(sessionId).isEmpty()) {
            logger.info("Initializing system prompt for new session: {}", sessionId);
            chatSessionService.addMessage(sessionId, new SystemMessage(systemPromptText));
        }

        // Add user message
        logger.info("User message [session: {}]: {}", sessionId, userText);
        chatSessionService.addMessage(sessionId, new UserMessage(userText));

        // Reset iterations for a new user request
        chatSessionService.resetIterations(sessionId);

        return advanceAgentLoop(sessionId);
    }

    public ChatResponseDTO handleToolApproval(String sessionId, String callId, String functionName, JsonNode result) {
        logger.info("Tool approval [session: {}] for '{}' (callId: {}), result: {}", sessionId, functionName, callId,
                result);
        // Append the tool result back to the LLM memory
        ToolResponse toolResponse = new ToolResponse(callId, functionName, result.toString());
        chatSessionService.addMessage(sessionId,
                ToolResponseMessage.builder().responses(List.of(toolResponse)).build());

        // Let the LLM continue reasoning based on the tool result
        return advanceAgentLoop(sessionId);
    }

    public ChatResponseDTO handleToolApprovals(String sessionId, List<ToolResponse> toolResponses) {
        logger.info("Bulk tool approvals [session: {}] for {} tools", sessionId, toolResponses.size());
        chatSessionService.addMessage(sessionId,
                ToolResponseMessage.builder().responses(toolResponses).build());
        return advanceAgentLoop(sessionId);
    }

    public ChatResponseDTO handleToolRejection(String sessionId, String callId, String functionName) {
        logger.info("Tool rejection [session: {}] for '{}' (callId: {})", sessionId, functionName, callId);
        // Feed back to the LLM that the user rejected the operation
        ToolResponse toolResponse = new ToolResponse(callId, functionName,
                "{\"error\": \"User explicitly REJECTED this tool execution.\"}");
        chatSessionService.addMessage(sessionId,
                ToolResponseMessage.builder().responses(List.of(toolResponse)).build());

        return advanceAgentLoop(sessionId);
    }

    private ChatResponseDTO advanceAgentLoop(String sessionId) {
        int iterations = chatSessionService.incrementIterations(sessionId);
        if (iterations > maxIterations) {
            logger.warn("[RULE: Agent Loop] Max iterations ({}) exceeded for session: {}", maxIterations, sessionId);
            return new ChatResponseDTO("ERROR",
                    "Error: Maximum agent iterations reached. Transitioning to manual control.", null);
        }

        List<Message> currentHistory = new ArrayList<>(chatSessionService.getMessages(sessionId));

        Set<String> toolNames = toolRegistryService.getAvailableToolNames();

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .toolCallbacks(toolRegistryService.getToolCallbacks())
                .internalToolExecutionEnabled(false)
                .build();

        // [REASONING] Goal: Perform the next step in the agent reasoning loop.
        // We need to decide whether to continue calling tools or provide a final
        // answer.
        logger.info("[REASONING] Session {}: Deciding next balanced step. History size: {}, Available tools: {}",
                sessionId, currentHistory.size(), toolNames.size());

        Prompt prompt = new Prompt(currentHistory, options);

        // [RULE: LLM Logging] Log rendered prompt (full history)
        try {
            String fullPrompt = currentHistory.stream()
                    .map(m -> "[" + m.getMessageType() + "]: " + m.getText())
                    .collect(Collectors.joining("\n---\n"));
            logger.debug("--- [FULL PROMPT START] ---\n{}\n--- [FULL PROMPT END] ---", fullPrompt);
        } catch (Exception e) {
            logger.warn("Failed to log full prompt: {}", e.getMessage());
        }

        logger.info("Sending request to LLM [session: {}]...", sessionId);

        ChatResponse response = chatModel.call(prompt);

        // [RULE: LLM Logging] Log full JSON response
        try {
            String jsonResponse = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response);
            logger.debug("--- [FULL LLM RESPONSE START] ---\n{}\n--- [FULL LLM RESPONSE END] ---", jsonResponse);
        } catch (Exception e) {
            logger.warn("Failed to log full JSON response: {}", e.getMessage());
        }

        Generation generation = response.getResult();
        AssistantMessage assistantMessage = generation.getOutput();

        // Add assistant's response to memory
        chatSessionService.addMessage(sessionId, assistantMessage);

        // Check if the LLM wants to call a tool (intercepted via proxy)
        if (assistantMessage.hasToolCalls()) {
            List<ToolCallRequest> requests = assistantMessage.getToolCalls().stream()
                    .map(call -> {
                        try {
                            JsonNode argsNode = objectMapper.readTree(call.arguments());
                            logger.info("LLM requested tool call [session: {}]: {} with args: {}", sessionId,
                                    call.name(), argsNode);
                            return new ToolCallRequest(call.id(), call.name(), argsNode);
                        } catch (Exception e) {
                            logger.error("Failed to parse tool arguments for {} [session: {}]: {}", call.name(),
                                    sessionId, call.arguments(), e);
                            return new ToolCallRequest(call.id(), call.name(), objectMapper.createObjectNode());
                        }
                    })
                    .collect(Collectors.toList());

            return new ChatResponseDTO("TOOL_CALL", assistantMessage.getText(), requests);
        }

        // Final text answer
        logger.info("LLM provided text response [session: {}]: {}", sessionId, assistantMessage.getText());
        return new ChatResponseDTO("TEXT", assistantMessage.getText(), null);
    }
}
