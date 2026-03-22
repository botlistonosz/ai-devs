package dev.aidevs.agent.modules.s1e4;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.aidevs.agent.tools.Tool;
import dev.aidevs.agent.util.HttpHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SubmitDeclarationTool implements Tool {
    private static final Logger logger = LoggerFactory.getLogger(SubmitDeclarationTool.class);
    private static final String VERIFY_URL = "https://hub.ag3nts.org/verify";

    private final HttpHelper httpHelper;
    private final ObjectMapper objectMapper;

    public SubmitDeclarationTool(HttpHelper httpHelper, ObjectMapper objectMapper) {
        this.httpHelper = httpHelper;
        this.objectMapper = objectMapper;
        logger.info("SubmitDeclarationTool initialized");
    }

    @Override
    public String name() {
        return "submit_declaration";
    }

    @Override
    public String schemaPath() {
        return "modules/s1e4/schemas/submit_declaration.json";
    }

    @Override
    public JsonNode execute(JsonNode args) {
        try {
            String token = httpHelper.getApiToken();
            String declaration = args.path("declaration").asText("");

            if (declaration.isEmpty()) {
                return httpHelper.createErrorNode("declaration is required");
            }

            ObjectNode answerNode = objectMapper.createObjectNode();
            answerNode.put("declaration", declaration);

            ObjectNode payload = objectMapper.createObjectNode();
            payload.put("apikey", token);
            payload.put("task", "sendit");
            payload.set("answer", answerNode);

            logger.info("Submitting declaration for task 'sendit'");
            JsonNode result = httpHelper.executePost(VERIFY_URL, payload.toString());
            logger.info("Verification response: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Failed to submit declaration: {}", e.getMessage(), e);
            return httpHelper.createErrorNode(e.getMessage());
        }
    }
}
