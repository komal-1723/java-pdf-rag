package com.pdfqa.llm;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pdfqa.config.Config;

public class LLMApiClient implements LLMService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public LLMApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String generateAnswer(String prompt)
            throws IOException, InterruptedException {

        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException(
                    "Prompt cannot be null or empty."
            );
        }

        Map<String, Object> userMessage = Map.of(
                "role", "user",
                "content", prompt
        );

        Map<String, Object> requestBody = Map.of(
                "model", Config.LLM_MODEL,
                "messages", List.of(userMessage),
                "stream", false,
                "options", Map.of(
                        "temperature", 0.2
                )
        );

        String jsonBody =
                objectMapper.writeValueAsString(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Config.LLM_API_URL))
                .header(
                        "Content-Type",
                        "application/json"
                )
                .POST(
                        HttpRequest.BodyPublishers.ofString(
                                jsonBody
                        )
                )
                .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new IOException(
                    "LLM API request failed. HTTP status: "
                            + response.statusCode()
                            + ", response: "
                            + response.body()
            );
        }

        JsonNode root =
                objectMapper.readTree(response.body());

        JsonNode answerNode =
                root.path("message")
                        .path("content");

        if (answerNode.isMissingNode()
                || answerNode.isNull()
                || answerNode.asText().isBlank()) {

            throw new IOException(
                    "Invalid Ollama LLM response: "
                            + "answer not found."
            );
        }

        return answerNode.asText().trim();
    }
}