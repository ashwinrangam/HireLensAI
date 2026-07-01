package com.hirelens.search.recommendation.dto;

import java.util.List;

public record PaginatedRecommendationsResponse<T>(
        List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PaginatedRecommendationsResponse<T> of(
            List<T> allItems, int page, int size) {
        int safeSize = Math.max(1, size);
        int safePage = Math.max(0, page);
        long total = allItems.size();
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);
        int fromIndex = Math.min(safePage * safeSize, allItems.size());
        int toIndex = Math.min(fromIndex + safeSize, allItems.size());
        List<T> pageContent = allItems.subList(fromIndex, toIndex);
        return new PaginatedRecommendationsResponse<>(
                pageContent, safePage, safeSize, total, totalPages);
    }
}
