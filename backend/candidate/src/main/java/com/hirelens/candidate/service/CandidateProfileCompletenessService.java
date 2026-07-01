package com.hirelens.candidate.service;

import com.hirelens.candidate.dto.ProfileCompletenessResponse;
import com.hirelens.candidate.entity.Candidate;
import com.hirelens.candidate.entity.Resume;
import com.hirelens.candidate.entity.ResumeParsedStatus;
import com.hirelens.candidate.profile.ProfileCompletenessInput;
import com.hirelens.candidate.profile.ProfileCompletenessScorer;
import com.hirelens.candidate.repository.ResumeRepository;
import com.hirelens.common.profile.ProfileCompletenessEnrichmentReader;
import com.hirelens.common.profile.ProfileCompletenessEnrichmentSnapshot;
import java.util.Comparator;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateProfileCompletenessService {

    private final CandidateContextService candidateContextService;
    private final ResumeRepository resumeRepository;
    private final ProfileCompletenessScorer scorer;
    private final ObjectProvider<ProfileCompletenessEnrichmentReader> enrichmentReaderProvider;

    public CandidateProfileCompletenessService(
            CandidateContextService candidateContextService,
            ResumeRepository resumeRepository,
            ProfileCompletenessScorer scorer,
            ObjectProvider<ProfileCompletenessEnrichmentReader> enrichmentReaderProvider) {
        this.candidateContextService = candidateContextService;
        this.resumeRepository = resumeRepository;
        this.scorer = scorer;
        this.enrichmentReaderProvider = enrichmentReaderProvider;
    }

    @Transactional(readOnly = true)
    public ProfileCompletenessResponse getMyProfileCompleteness() {
        Candidate candidate = candidateContextService.requireActiveCandidateProfile();
        List<Resume> resumes = resumeRepository.findByCandidateIdAndActiveTrue(candidate.getId());
        ProfileCompletenessEnrichmentSnapshot enrichmentSnapshot = loadEnrichmentSnapshot(candidate.getId());

        ProfileCompletenessInput input = buildInput(candidate, resumes, enrichmentSnapshot);
        return scorer.score(input);
    }

    private ProfileCompletenessInput buildInput(
            Candidate candidate,
            List<Resume> resumes,
            ProfileCompletenessEnrichmentSnapshot enrichmentSnapshot) {
        Resume latestParsedResume =
                resumes.stream()
                        .filter(resume -> resume.getParsedStatus() == ResumeParsedStatus.PARSED)
                        .max(Comparator.comparing(Resume::getUploadedAt))
                        .orElse(null);

        return new ProfileCompletenessInput(
                candidate.getHeadline(),
                candidate.getLocation(),
                candidate.getPhone(),
                candidate.getContactEmail(),
                candidate.getExperienceSummary(),
                candidate.getSkills(),
                latestParsedResume != null,
                latestParsedResume != null ? latestParsedResume.getExtractedText() : null,
                enrichmentSnapshot.hasEnrichmentSkills(),
                enrichmentSnapshot.hasEnrichmentExperience(),
                enrichmentSnapshot.enrichmentReviewed());
    }

    private ProfileCompletenessEnrichmentSnapshot loadEnrichmentSnapshot(Long candidateId) {
        ProfileCompletenessEnrichmentReader reader = enrichmentReaderProvider.getIfAvailable();
        if (reader == null) {
            return emptyEnrichmentSnapshot();
        }
        return reader.findByCandidateId(candidateId).orElseGet(this::emptyEnrichmentSnapshot);
    }

    private ProfileCompletenessEnrichmentSnapshot emptyEnrichmentSnapshot() {
        return new ProfileCompletenessEnrichmentSnapshot(false, false, false);
    }
}
