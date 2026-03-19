package dev.aidevs.agent.model;

import java.util.List;

public record ChatResponseDTO(
        String type, // "TEXT" or "TOOL_CALL"
        String textContent,
        List<ToolCallRequest> toolCalls
) {}
