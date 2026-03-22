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
public class CheckPackageTool implements Tool {
    private static final Logger logger = LoggerFactory.getLogger(CheckPackageTool.class);
    private static final String PACKAGES_API_URL = "https://hub.ag3nts.org/api/packages";

    private final HttpHelper httpHelper;
    private final ObjectMapper objectMapper;

    public CheckPackageTool(HttpHelper httpHelper, ObjectMapper objectMapper) {
        this.httpHelper = httpHelper;
        this.objectMapper = objectMapper;
        logger.info("CheckPackageTool initialized");
    }

    @Override
    public String name() {
        return "check_package";
    }

    @Override
    public String schemaPath() {
        return "modules/s1e3/schemas/check_package.json";
    }

    @Override
    public JsonNode execute(JsonNode args) {
        try {
            String token = httpHelper.getApiToken();
            String packageId = args.hasNonNull("packageid") ? args.get("packageid").asText() : "";

            if (packageId.isEmpty()) {
                return httpHelper.createErrorNode("packageid is required");
            }

            ObjectNode payload = objectMapper.createObjectNode();
            payload.put("apikey", token);
            payload.put("action", "check");
            payload.put("packageid", packageId);

            logger.info("Checking package '{}' with payload: {}", packageId, payload);
            JsonNode result = httpHelper.executePost(PACKAGES_API_URL, payload.toString());
            logger.info("Package check response: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Failed to check package: {}", e.getMessage(), e);
            return httpHelper.createErrorNode(e.getMessage());
        }
    }
}
