package dev.aidevs.agent.modules.s1e4;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.aidevs.agent.tools.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class GetDocumentationTool implements Tool {
    private static final Logger logger = LoggerFactory.getLogger(GetDocumentationTool.class);
    private final ObjectMapper objectMapper;

    public GetDocumentationTool(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String name() {
        return "get_documentation";
    }

    @Override
    public String schemaPath() {
        return "modules/s1e4/schemas/get_documentation.json";
    }

    @Override
    public JsonNode execute(JsonNode args) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://hub.ag3nts.org/dane/doc/index.md"))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            logger.info("Fetched documentation successfully. Size: {}", response.body().length());
            return objectMapper.createObjectNode().put("documentation", response.body());
        } catch (Exception e) {
            logger.error("Failed to fetch documentation", e);
            return objectMapper.createObjectNode().put("error", e.getMessage());
        }
    }
}
