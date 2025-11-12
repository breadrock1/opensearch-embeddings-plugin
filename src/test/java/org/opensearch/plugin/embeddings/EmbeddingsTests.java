/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.plugin.embeddings;

import org.apache.lucene.util.ResourceLoader;
import org.opensearch.plugin.embeddings.processor.chunker.ChunkingStrategy;
import org.opensearch.plugin.embeddings.processor.chunker.TextChunker;
import org.opensearch.test.OpenSearchTestCase;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class EmbeddingsTests extends OpenSearchTestCase {
    private int chunkSize = 700;
    private int chunkOverlap = 30;
    private String sourceTextFilePath =  "source-text.txt";

    public void testFixedSizeStrategyChunking() throws IOException {
        String sourceText = loadSourceTextContent(sourceTextFilePath);
        List<String> chunks = TextChunker.chunkText(sourceText, ChunkingStrategy.FIXED_SIZE, chunkSize, chunkOverlap);
        assertEquals(4, chunks.size());
    }

    public void testSentenceStrategyText() throws IOException {
        String sourceText = loadSourceTextContent(sourceTextFilePath);
        List<String> chunks = TextChunker.chunkText(sourceText, ChunkingStrategy.SENTENCE, chunkSize, chunkOverlap);
        assertEquals(18, chunks.size());
    }

    public void testParagraphStrategyText() throws IOException {
        String sourceText = loadSourceTextContent(sourceTextFilePath);
        List<String> chunks = TextChunker.chunkText(sourceText, ChunkingStrategy.PARAGRAPH, chunkSize, chunkOverlap);
        assertEquals(8, chunks.size());
    }

    private String loadSourceTextContent(String filePath) throws IOException {
        ClassLoader classLoader = ResourceLoader.class.getClassLoader();
        try (InputStream is = classLoader.getResourceAsStream(filePath)) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new IOException(e);
        }
    }
}
