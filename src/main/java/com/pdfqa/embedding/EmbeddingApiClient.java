package com.pdfqa.embedding;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pdfqa.config.Config;

public class EmbeddingApiClient implements EmbeddingService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public EmbeddingApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public float[] generateEmbedding(String text)
            throws IOException, InterruptedException {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "Text cannot be null or empty."
            );
        }

        Map<String, Object> requestBody = Map.of(
                "model", Config.EMBEDDING_MODEL,
                "prompt", text
        );

        String jsonBody =
                objectMapper.writeValueAsString(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Config.EMBEDDING_API_URL))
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
                    "Embedding API request failed. HTTP status: "
                            + response.statusCode()
                            + ", response: "
                            + response.body()
            );
        }

        JsonNode root =
                objectMapper.readTree(response.body());

        JsonNode embeddingNode =
                root.path("embedding");

        if (!embeddingNode.isArray()) {
            throw new IOException(
                    "Invalid Ollama embedding response: "
                            + "embedding not found."
            );
        }

        float[] embedding =
                new float[embeddingNode.size()];

        for (int i = 0;
             i < embeddingNode.size();
             i++) {

            embedding[i] =
                    (float) embeddingNode
                            .get(i)
                            .asDouble();
        }

        return embedding;
    }
}