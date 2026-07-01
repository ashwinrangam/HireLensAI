package com.hirelens.search.embedding;

import com.hirelens.search.embedding.model.EmbeddingResult;

public interface EmbeddingProvider {

    EmbeddingResult generateEmbedding(String text);
}
