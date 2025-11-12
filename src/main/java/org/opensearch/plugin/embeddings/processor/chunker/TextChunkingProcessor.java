/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.plugin.embeddings.processor.chunker;

import org.opensearch.ingest.AbstractProcessor;
import org.opensearch.ingest.ConfigurationUtils;
import org.opensearch.ingest.IngestDocument;
import org.opensearch.ingest.Processor;

import java.util.List;
import java.util.Map;

/**
 * Chunker Processor.
 */
public class TextChunkingProcessor extends AbstractProcessor {
    /**
     * Processor name field.
     */
    public static final String TYPE = "text_chunker";

    /**
     * Source field name to tokenize.
     */
    private final String inputField;

    /**
     * Target field name of @IngestDocument to store embeddings.
     */
    private final String targetField;

    /**
     * Chunking strategy.
     */
    private final ChunkingStrategy chunkingStrategy;

    /**
     * Each chunk size.
     */
    private final int chunkSize;

    /**
     * Each chunk overlap.
     */
    private final int chunkOverlap;

    /**
     * Full constructor.
     *
     * @param tag processor tag field.
     * @param description description field.
     * @param inputField input field with content.
     * @param targetField target field to store chunks.
     * @param chunkingStrategy chunking strategy.
     * @param chunkSize each chunk size.
     * @param chunkOverlap each chunk overlap.
     */
    public TextChunkingProcessor(String tag,
                                 String description,
                                 String inputField,
                                 String targetField,
                                 ChunkingStrategy chunkingStrategy,
                                 int chunkSize,
                                 int chunkOverlap)
    {
        super(tag, description);
        this.inputField = inputField;
        this.targetField = targetField;
        this.chunkingStrategy = chunkingStrategy;
        this.chunkSize = chunkSize;
        this.chunkOverlap = chunkOverlap;
    }

    /**
     * Implementation of parent base execute processor method.
     */
    @Override
    public IngestDocument execute(IngestDocument document) {
        try {
            String text = document.getFieldValue(this.inputField, String.class, true);
            if (text == null || text.trim().isEmpty()) {
                return document;
            }

            // Chunk the text
            List<String> chunks = TextChunker.chunkText(text, chunkingStrategy, chunkSize, chunkOverlap);

            // Store chunks in the document
            if (!chunks.isEmpty()) {
                document.setFieldValue(this.targetField, chunks);
            }

            return document;
        } catch (Exception e) {
            throw new RuntimeException("failed to process text chunker: " + e.getMessage(), e);
        }
    }

    /**
     * Returns processor name.
     */
    @Override
    public String getType() {
        return TextChunkingProcessor.TYPE;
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
            String embeddingsField = ConfigurationUtils.readStringProperty(TYPE, tag, config, "target_field", "text_chunks");
            String strategyStr = ConfigurationUtils.readStringProperty(TYPE, tag, config, "chunking_strategy", "FIXED_SIZE");
            ChunkingStrategy chunkingStrategy = ChunkingStrategy.valueOf(strategyStr);

            int chunkSize = ConfigurationUtils.readIntProperty(TYPE, tag, config, "chunk_size", 768);
            int chunkOverlap = ConfigurationUtils.readIntProperty(TYPE, tag, config, "chunk_overlap", 100);

            return new TextChunkingProcessor(
                tag,
                description,
                inputField,
                embeddingsField,
                chunkingStrategy,
                chunkSize,
                chunkOverlap
            );
        }
    }
}
