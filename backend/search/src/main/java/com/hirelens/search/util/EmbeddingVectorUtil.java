package com.hirelens.search.util;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class EmbeddingVectorUtil {

    private EmbeddingVectorUtil() {}

    public static String serialize(float[] vector) {
        return Arrays.stream(toDoubleArray(vector))
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));
    }

    public static float[] deserialize(String serialized) {
        if (serialized == null || serialized.isBlank()) {
            return new float[0];
        }
        return Arrays.stream(serialized.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Float::parseFloat)
                .collect(Collectors.collectingAndThen(Collectors.toList(), EmbeddingVectorUtil::toFloatArray));
    }

    private static double[] toDoubleArray(float[] vector) {
        double[] values = new double[vector.length];
        for (int i = 0; i < vector.length; i++) {
            values[i] = vector[i];
        }
        return values;
    }

    private static float[] toFloatArray(java.util.List<Float> values) {
        float[] vector = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            vector[i] = values.get(i);
        }
        return vector;
    }
}
