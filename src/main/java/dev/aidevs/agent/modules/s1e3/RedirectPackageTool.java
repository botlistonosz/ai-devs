package dev.aidevs.agent.modules.s1e3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.aidevs.agent.tools.Tool;
import dev.aidevs.agent.util.HttpHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class RedirectPackageTool implements Tool {
    private static final Logger logger = LoggerFactory.getLogger(RedirectPackageTool.class);
    private static final String PACKAGES_API_URL = "https://hub.ag3nts.org/api/packages";

    private final HttpHelper httpHelper;
    private final ObjectMapper objectMapper;

    public RedirectPackageTool(HttpHelper httpHelper, ObjectMapper objectMapper) {
        this.httpHelper = httpHelper;
        this.objectMapper = objectMapper;
        logger.info("RedirectPackageTool initialized");
    }

    @Override
    public String name() {
        return "redirect_package";
    }

    @Override
    public String schemaPath() {
        return "modules/s1e3/schemas/redirect_package.json";
    }

    @Override
    public JsonNode execute(JsonNode args) {
        try {
            String token = httpHelper.getApiToken();
            String packageId = args.hasNonNull("packageid") ? args.get("packageid").asText() : "";
            String destination = args.hasNonNull("destination") ? args.get("destination").asText() : "";
            String code = args.hasNonNull("code") ? args.get("code").asText() : "";

            if (packageId.isEmpty() || destination.isEmpty() || code.isEmpty()) {
                return httpHelper.createErrorNode("packageid, destination, and code are required");
            }

            ObjectNode payload = objectMapper.createObjectNode();
            payload.put("apikey", token);
            payload.put("action", "redirect");
            payload.put("packageid", packageId);
            payload.put("destination", destination);
            payload.put("code", code);

            logger.info("Redirecting package '{}' to '{}' with payload: {}", packageId, destination, payload);
            JsonNode result = httpHelper.executePost(PACKAGES_API_URL, payload.toString());
            logger.info("Package redirect response: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Failed to redirect package: {}", e.getMessage(), e);
            return httpHelper.createErrorNode(e.getMessage());
        }
    }
}
