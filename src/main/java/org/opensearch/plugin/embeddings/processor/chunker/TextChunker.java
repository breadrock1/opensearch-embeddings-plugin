/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.plugin.embeddings.processor.chunker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Text chunker helper class.
 */
public class TextChunker {
    /**
     * Regex to find all sentences.
     */
    private static final Pattern SENTENCE_PATTERN = Pattern.compile("(?<=[.!?])\\s+");

    /**
     * Regex to find all paragraphs.
     */
    private static final Pattern PARAGRAPH_PATTERN = Pattern.compile("\\n\\s*\\n");

    /**
     * Main method tp chunk text.
     *
     * @param text content to chunk.
     * @param strategy how chunking text.
     * @param chunkSize size parameter for ChunkingStrategy::FixedSize strategy.
     * @param overlap overlap parameter of chunking text.
     * @return chunks of List String.
     */
    public static List<String> chunkText(String text,
                                         ChunkingStrategy strategy,
                                         int chunkSize,
                                         int overlap)
    {
        if (text == null || text.trim().isEmpty()) {
            return new ArrayList<>();
        }

        return switch (strategy) {
            case FIXED_SIZE -> fixedSizeChunking(text, chunkSize, overlap);
            case SENTENCE -> sentenceChunking(text, chunkSize, overlap);
            case PARAGRAPH -> paragraphChunking(text);
            default -> fixedSizeChunking(text, chunkSize, overlap);
        };
    }

    /**
     * Chunks by ChunkingStrategy::FixedSize strategy.
     *
     * @param text content to chunk.
     * @param chunkSize size parameter for ChunkingStrategy::FixedSize strategy.
     * @param overlap overlap parameter of chunking text.
     * @return List<String> of chunks.
     */
    private static List<String> fixedSizeChunking(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty() || chunkSize <= 0) {
            return chunks;
        }

        if (overlap >= chunkSize) {
            throw new IllegalArgumentException("Overlap must be smaller than chunk size");
        }

        int start = 0;
        int textLength = text.length();

        while (start < textLength) {
            int end = Math.min(start + chunkSize, textLength);
            String chunk = text.substring(start, end);
            chunks.add(chunk);

            // Move forward by chunk size minus overlap
            start += chunkSize - overlap;
        }

        return chunks;
    }

    /**
     * Chunks by ChunkingStrategy::Sentence strategy.
     *
     * @param text content to chunk.
     * @param chunkSize size parameter for ChunkingStrategy::Sentence strategy.
     * @param overlap overlap parameter of chunking text.
     * @return List<String> of chunks.
     */
    private static List<String> sentenceChunking(String text, int chunkSize, int overlap) {
        String[] sentences = SENTENCE_PATTERN.split(text);
        return Arrays.stream(sentences)
                .map((it) -> TextChunker.fixedSizeChunking(it, chunkSize, overlap))
                .flatMap(Collection::stream)
                .toList();
    }

    /**
     * Chunks by ChunkingStrategy::Paragraph strategy.
     *
     * @param text content to chunk.
     * @return List<String> of chunks.
     */
    private static List<String> paragraphChunking(String text) {
        String[] paragraphs = PARAGRAPH_PATTERN.split(text);
        List<String> chunks = new ArrayList<>();

        for (String paragraph : paragraphs) {
            if (!paragraph.trim().isEmpty()) {
                chunks.add(paragraph.trim());
            }
        }

        return chunks;
    }
}

