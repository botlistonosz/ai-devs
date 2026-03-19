package dev.aidevs.agent.model;

import com.fasterxml.jackson.databind.JsonNode;

public record ToolCallRequest(
                String callId,
                String functionName,
                JsonNode arguments) {
}
