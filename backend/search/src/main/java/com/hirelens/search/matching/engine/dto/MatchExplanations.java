package com.hirelens.search.matching.engine.dto;

import java.util.List;

public record MatchExplanations(List<String> positives, List<String> negatives) {}
