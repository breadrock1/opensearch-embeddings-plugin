/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.plugin.embeddings.processor.tokenizer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * Helper class of tokenize processing.
 */
public class TextTokenizer {
    /**
     * Embeddings server API URL.
     */
    private final String apiURL;

    /**
     * Embeddings server API Key.
     */
    private final String apiKey;

    /**
     * Embeddings server model name.
     */
    private final String modelName;

    /**
     * Timeout of Http request.
     */
    private final Duration timeout;

    /**
     * ObjectMapper to deserialize response.
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Full constructor.
     *
     * @param apiURL embeddings service API URL.
     * @param apiKey embeddings service API Key.
     * @param modelName embeddings service model name.
     * @param timeout http request timeout.
     */
    public TextTokenizer(String apiURL,
                         String apiKey,
                         String modelName,
                         Duration timeout)
    {
        this.apiURL = apiURL;
        this.apiKey = apiKey;
        this.modelName = modelName;
        this.timeout = timeout;
    }

    /**
     * Method to compute tokens from passed chunk content.
     *
     * @param text content to chunking.
     * @return TokensResponse object.
     * @throws InterruptedException while http request has been interrupted.
     * @throws IOException when failed to red response data.
     */
    public TokensResponse tokenizeText(String text) throws InterruptedException, IOException {
        try (HttpClient httpClient = HttpClient.newHttpClient()) {
            TokensRequest request = new TokensRequest(text, this.modelName);
            String jsonRequest = objectMapper.writeValueAsString(request);

            URI url = URI.create(this.apiURL);
            HttpRequest.BodyPublisher body = HttpRequest.BodyPublishers.ofString(jsonRequest);
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + this.apiKey)
                    .timeout(this.timeout)
                    .uri(url)
                    .POST(body)
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            List<TokensResponse> allTokens = objectMapper.readValue(response.body(), new TypeReference<>() {});

            httpClient.close();

            return allTokens.getFirst();
        }
    }
}
