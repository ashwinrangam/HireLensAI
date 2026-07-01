package com.hirelens.search.embedding.model;

import java.util.List;

public record JobProfileText(
        Long jobId, String fullText, String sourceHash, String title, List<String> skills) {}
