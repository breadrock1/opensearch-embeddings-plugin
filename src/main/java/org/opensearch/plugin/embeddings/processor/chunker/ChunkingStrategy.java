/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.plugin.embeddings.processor.chunker;

/**
 * Chunking strategy enum class.
 */
public enum ChunkingStrategy {
    /**
     * By fixed size.
     */
    FIXED_SIZE,

    /**
     * By each sentence.
     */
    SENTENCE,

    /**
     * By each paragraph.
     */
    PARAGRAPH
}
