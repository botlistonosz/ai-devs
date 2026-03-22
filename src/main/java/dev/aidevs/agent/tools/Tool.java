package dev.aidevs.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;

public interface Tool {
    /**
     * @return The unique name of the tool (must match the name in the JSON schema).
     */
    String name();

    /**
     * Executes the tool with the given arguments.
     * 
     * @param args The JSON arguments provided by the LLM.
     * @return The result as a JSON node.
     */
    JsonNode execute(JsonNode args);

    /**
     * @return The path to the JSON schema describing this tool.
     */
    String schemaPath();
}
