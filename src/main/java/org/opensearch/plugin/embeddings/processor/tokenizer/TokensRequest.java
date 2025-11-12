/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.plugin.embeddings.processor.tokenizer;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO TokensRequest.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class TokensRequest {
    /**
     * Content to compute tokens.
     */
    @JsonProperty("content")
    public String content;

    /**
     * Model name of embeddings.
     */
    @JsonProperty("model")
    public String model;

    /**
     * Full constructor.
     *
     * @param text common content text data.
     * @param model embeddings model name.
     */
    public TokensRequest(String text, String model) {
        this.content = text;
        this.model = model;
    }
}
