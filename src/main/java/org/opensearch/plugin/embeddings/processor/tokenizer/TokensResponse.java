/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.plugin.embeddings.processor.tokenizer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTO TokensResponse.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TokensResponse {
    /**
     * Computed tokens.
     */
    @JsonProperty("tokens")
    public List<float[]> tokens;

    /**
     * Full constructor.
     *
     * @param tokens array list of computed tokens by chunk text.
     */
    public TokensResponse(List<float[]> tokens) {
        this.tokens = tokens;
    }
}
