/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.plugin.embeddings.processor.tokenizer;

import org.opensearch.ingest.AbstractProcessor;
import org.opensearch.ingest.ConfigurationUtils;
import org.opensearch.ingest.IngestDocument;
import org.opensearch.ingest.Processor;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Tokenizer Processor.
 */
public class TextTokenizerProcessor extends AbstractProcessor {
    /**
     * Processor name field.
     */
    public static final String TYPE = "text_tokenizer";

    /**
     * Source field name to tokenize.
     */
    private final String inputField;

    /**
     * Target field name of @IngestDocument to store embeddings.
     */
    private final String targetField;

    /**
     * Http request timeout.
     */
    private final Duration timeout;

    /**
     * TextTokenizer class helper instance.
     */
    private final TextTokenizer tokenizer;

    /**
     * Full constructor.
     *
     * @param tag processor tag field.
     * @param description description field.
     * @param inputField input field with content chunks.
     * @param targetField target field to store embeddings.
     * @param apiURL embeddings service API URL.
     * @param apiKey embeddings service API Key.
     * @param modelName embeddings service model name.
     * @param timeout http request timeout.
     */
    protected TextTokenizerProcessor(String tag,
                                     String description,
                                     String inputField,
                                     String targetField,
                                     String apiURL,
                                     String apiKey,
                                     String modelName,
                                     int timeout)
    {
        super(tag, description);
        this.inputField = inputField;
        this.targetField = targetField;
        this.timeout = Duration.ofSeconds(timeout);
        this.tokenizer = new TextTokenizer(apiURL, apiKey, modelName, this.timeout);
    }

    /**
     * Implementation of parent base execute processor method.
     */
    @Override
    public IngestDocument execute(IngestDocument document) {
        try {
            List<String> chunks = document.getFieldValue(this.inputField, List.class);

            // Get embeddings for each chunk
            List<TokensResponse> tokens = chunks
                    .stream()
                    .map((it) -> {
                        try {
                            return this.tokenizer.tokenizeText(it);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .toList();

            // Convert all computer tokens to available for ingest document inserting
            List<Map<String, float[]>> result = tokens
                    .stream()
                    .map((it) -> Map.of("knn", it.tokens.getFirst()))
                    .toList();

            document.setFieldValue(this.targetField, result);

            return document;
        } catch (Exception e) {
            throw new RuntimeException("failed to process text tokenizer: " + e.getMessage(), e);
        }
    }

    /**
     * Returns processor name.
     */
    @Override
    public String getType() {
        return TextTokenizerProcessor.TYPE;
    }

    /**
     * Factory class to integrate processor to Opensearch.
     */
    public static class Factory implements Processor.Factory {
        /**
         * Opensearch ingest parameters.
         */
        private final Parameters parameters;

        /**
         * Base constructor.
         *
         * @param parameters processor parameters.
         */
        public Factory(Parameters parameters) {
            this.parameters = parameters;
        }

        /**
         * Base method to create ingest.
         */
        @Override
        public Processor create(Map<String, Processor.Factory> processorFactories,
                                String tag,
                                String description,
                                Map<String, Object> config)
        {
            String inputField = ConfigurationUtils.readStringProperty(TYPE, tag, config, "input_field");
            String targetField = ConfigurationUtils.readStringProperty(TYPE, tag, config, "target_field", "embeddings");
            String apiURL = ConfigurationUtils.readStringProperty(TYPE, tag, config, "api_url");
            String apiKey = ConfigurationUtils.readOptionalStringProperty(TYPE, tag, config, "api_key");
            String model = ConfigurationUtils.readStringProperty(TYPE, tag, config, "model", "text-embedding-ada-002");
            int timeout = ConfigurationUtils.readIntProperty(TYPE, tag, config, "timeout_seconds", 30);

            return new TextTokenizerProcessor(
                tag,
                description,
                inputField,
                targetField,
                apiURL,
                apiKey,
                model,
                timeout
            );
        }
    }
}
