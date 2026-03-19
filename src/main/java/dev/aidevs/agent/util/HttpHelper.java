package dev.aidevs.agent.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class HttpHelper {
    private static final Logger logger = LoggerFactory.getLogger(HttpHelper.class);
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public HttpHelper(ObjectMapper objectMapper) {
        this.httpClient = HttpClient.newBuilder().build();
        this.objectMapper = objectMapper;
    }

    public String getApiToken() {
        String token = System.getenv("AI_DEV_API_TOKEN");
        if (token == null || token.isBlank()) {
            throw new RuntimeException("AI_DEV_API_TOKEN environment variable is not set.");
        }
        return token;
    }

    public JsonNode executeGet(String url) {
        try {
            logger.debug("HTTP GET: {}", url);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            logger.debug("HTTP GET response ({}): {}", response.statusCode(), response.body());
            return parseResponse(response);
        } catch (Exception e) {
            logger.error("HTTP GET failed for {}: {}", url, e.getMessage());
            return createErrorNode(e.getMessage());
        }
    }

    public JsonNode executePost(String url, String jsonBody) {
        try {
            logger.debug("HTTP POST: {} body: {}", url, jsonBody);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            logger.debug("HTTP POST response ({}): {}", response.statusCode(), response.body());
            return parseResponse(response);
        } catch (Exception e) {
            logger.error("HTTP POST failed for {}: {}", url, e.getMessage());
            return createErrorNode(e.getMessage());
        }
    }

    private JsonNode parseResponse(HttpResponse<String> response) {
        try {
            JsonNode body = objectMapper.readTree(response.body());
            if (response.statusCode() >= 400) {
                return createErrorNode("HTTP " + response.statusCode() + ": " + response.body());
            }
            return body;
        } catch (Exception e) {
            return createErrorNode("Failed to parse response: " + e.getMessage() + ". Body: " + response.body());
        }
    }

    public JsonNode createErrorNode(String message) {
        return objectMapper.createObjectNode().put("error", message);
    }
}
