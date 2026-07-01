package com.hirelens.search.matching.engine.dto;

import com.hirelens.candidate.entity.Candidate;
import java.util.List;

public record CandidateMatchSummary(
        Long candidateId,
        String firstName,
        String lastName,
        String headline,
        String location,
        List<String> skills) {

    public static CandidateMatchSummary from(Candidate candidate) {
        return new CandidateMatchSummary(
                candidate.getId(),
                candidate.getFirstName(),
                candidate.getLastName(),
                candidate.getHeadline(),
                candidate.getLocation(),
                candidate.getSkills());
    }
}
