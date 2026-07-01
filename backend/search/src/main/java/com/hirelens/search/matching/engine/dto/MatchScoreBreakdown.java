package com.hirelens.search.matching.engine.dto;

public record MatchScoreBreakdown(
        int skills,
        int experience,
        int domain,
        int location,
        int salary,
        Integer vector) {}
