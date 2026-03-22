package dev.aidevs.agent.modules.s1e3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.aidevs.agent.tools.Tool;
import dev.aidevs.agent.util.HttpHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SubmitAnswerTool implements Tool {
    private static final Logger logger = LoggerFactory.getLogger(SubmitAnswerTool.class);
    private static final String VERIFY_URL = "https://hub.ag3nts.org/verify";

    private final HttpHelper httpHelper;
    private final ObjectMapper objectMapper;
    private final String taskName;

    public SubmitAnswerTool(HttpHelper httpHelper, 
                            ObjectMapper objectMapper,
                            @Value("${agent.task-name:}") String taskName) {
        this.httpHelper = httpHelper;
        this.objectMapper = objectMapper;
        this.taskName = taskName;
        logger.info("SubmitAnswerTool initialized for task: '{}'", taskName);
    }

    @Override
    public String name() {
        return "submit_answer";
    }

    @Override
    public String schemaPath() {
        return "modules/s1e3/schemas/submit_answer.json";
    }

    @Override
    public JsonNode execute(JsonNode args) {
        try {
            String token = httpHelper.getApiToken();
            
            // Parse the answer — try to interpret it as JSON first, fall back to string
            JsonNode answerNode;
            String rawAnswer = args.hasNonNull("answer") ? args.get("answer").asText() : "";
            try {
                answerNode = objectMapper.readTree(rawAnswer);
            } catch (Exception e) {
                // Not valid JSON, use as plain string
                answerNode = objectMapper.valueToTree(rawAnswer);
            }

            ObjectNode payload = objectMapper.createObjectNode();
            payload.put("apikey", token);
            payload.put("task", taskName);
            payload.set("answer", answerNode);

            logger.info("Submitting answer for task '{}': {}", taskName, payload);
            JsonNode result = httpHelper.executePost(VERIFY_URL, payload.toString());
            logger.info("Verification response: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Failed to submit answer: {}", e.getMessage(), e);
            return httpHelper.createErrorNode(e.getMessage());
        }
    }
}
