package com.hirelens.search.embedding.model;

public record EmbeddingResult(String modelName, String vectorVersion, int dimensions, float[] vector) {}
