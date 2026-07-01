package com.hirelens.search.embedding;

import com.hirelens.search.config.SearchEmbeddingProperties;
import com.hirelens.search.embedding.model.EmbeddingResult;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class HashEmbeddingProvider implements EmbeddingProvider {

    private final SearchEmbeddingProperties properties;

    public HashEmbeddingProvider(SearchEmbeddingProperties properties) {
        this.properties = properties;
    }

    @Override
    public EmbeddingResult generateEmbedding(String text) {
        int dimensions = properties.getDimensions();
        float[] vector = new float[dimensions];
        byte[] seed = text.getBytes(StandardCharsets.UTF_8);

        for (int i = 0; i < dimensions; i++) {
            vector[i] = hashToUnitFloat(seed, i);
        }
        normalize(vector);

        return new EmbeddingResult(
                properties.getModelName(),
                properties.getVectorVersion(),
                dimensions,
                vector);
    }

    private float hashToUnitFloat(byte[] seed, int index) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(seed);
            digest.update(String.valueOf(index).getBytes(StandardCharsets.UTF_8));
            byte[] hash = digest.digest();
            int value = ((hash[0] & 0xFF) << 24) | ((hash[1] & 0xFF) << 16) | ((hash[2] & 0xFF) << 8) | (hash[3] & 0xFF);
            return (value / (float) Integer.MAX_VALUE) * 2f - 1f;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate embedding component", ex);
        }
    }

    private void normalize(float[] vector) {
        double sumSquares = 0;
        for (float value : vector) {
            sumSquares += value * value;
        }
        if (sumSquares == 0) {
            return;
        }
        float norm = (float) Math.sqrt(sumSquares);
        for (int i = 0; i < vector.length; i++) {
            vector[i] = vector[i] / norm;
        }
    }
}
