package dev.aidevs.agent.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.aidevs.agent.tools.Tool;
import dev.aidevs.agent.tools.cache.ToolCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ToolRegistryService {
    private static final Logger logger = LoggerFactory.getLogger(ToolRegistryService.class);
    private final Map<String, Tool> tools;
    private final ToolCache toolCache;
    private final ObjectMapper objectMapper;

    // Spring will automatically inject all implementations of 'Tool'
    public ToolRegistryService(List<Tool> toolList, ToolCache toolCache, ObjectMapper objectMapper) {
        this.tools = toolList.stream()
                .collect(Collectors.toMap(Tool::name, Function.identity()));
        this.toolCache = toolCache;
        this.objectMapper = objectMapper;
        logger.info("Registered {} tools: {}", tools.size(), tools.keySet());
    }

    public Set<String> getAvailableToolNames() {
        return tools.keySet();
    }

    public JsonNode executeTool(String functionName, JsonNode args) {
        Tool tool = tools.get(functionName);
        if (tool == null) {
            logger.warn("Unknown function requested: {}", functionName);
            return createErrorNode("Function '" + functionName + "' not found.");
        }

        // 1. Check Cache
        JsonNode cached = toolCache.get(functionName, args);
        if (cached != null) {
            return cached;
        }

        logger.info(">> Running Tool: {} with args: {}", functionName, args);
        JsonNode result;
        try {
            // 2. Execute
            result = tool.execute(args);
            logger.info("<< Tool {} result: {}", functionName, result);
        } catch (Exception e) {
            logger.error("Exception executing tool {}: {}", functionName, e.getMessage(), e);
            result = createErrorNode("Unexpected error executing " + functionName + ": " + e.getMessage());
        }

        // 3. Save to Cache
        if (result != null) {
            toolCache.put(functionName, args, result);
        }

        return result;
    }

    private JsonNode createErrorNode(String message) {
        ObjectNode err = objectMapper.createObjectNode();
        err.put("error", message);
        return err;
    }
}
