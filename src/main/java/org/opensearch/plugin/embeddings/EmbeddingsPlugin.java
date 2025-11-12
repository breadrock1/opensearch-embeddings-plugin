/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.plugin.embeddings;

import org.opensearch.plugin.embeddings.processor.chunker.TextChunkingProcessor;
import org.opensearch.plugin.embeddings.processor.tokenizer.TextTokenizerProcessor;
import org.opensearch.ingest.Processor;
import org.opensearch.plugins.IngestPlugin;
import org.opensearch.plugins.Plugin;

import java.util.HashMap;
import java.util.Map;

/**
 * Embeddings plugin for Opensearch that provides abilities to chunk text content and tokenize each chunk for ingest document.
 */
public class EmbeddingsPlugin extends Plugin implements IngestPlugin {

    @Override
    public Map<String, Processor.Factory> getProcessors(Processor.Parameters parameters) {
        TextChunkingProcessor.Factory textChunker = new TextChunkingProcessor.Factory(parameters);
        Processor.Factory textTokenizer = new TextTokenizerProcessor.Factory(parameters);

        Map<String, Processor.Factory> allProcessors = HashMap.newHashMap(2);
        allProcessors.put(TextChunkingProcessor.TYPE, textChunker);
        allProcessors.put(TextTokenizerProcessor.TYPE, textTokenizer);

        return allProcessors;
    }

}
