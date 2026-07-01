package com.hirelens.search.matching.explanation.dto;

import java.util.List;

public record MatchedFactors(
        List<String> skills,
        String experience,
        String domain,
        String location,
        String salary) {}
