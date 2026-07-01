package com.hirelens.ai.profile;

import com.hirelens.ai.entity.EnrichmentReviewStatus;
import com.hirelens.ai.entity.EnrichmentStatus;
import com.hirelens.ai.entity.ResumeEnrichment;
import com.hirelens.ai.repository.ResumeEnrichmentRepository;
import com.hirelens.common.profile.ProfileCompletenessEnrichmentReader;
import com.hirelens.common.profile.ProfileCompletenessEnrichmentSnapshot;
import java.util.Comparator;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumeEnrichmentCompletenessReader implements ProfileCompletenessEnrichmentReader {

    private final ResumeEnrichmentRepository enrichmentRepository;

    public ResumeEnrichmentCompletenessReader(ResumeEnrichmentRepository enrichmentRepository) {
        this.enrichmentRepository = enrichmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProfileCompletenessEnrichmentSnapshot> findByCandidateId(Long candidateId) {
        return enrichmentRepository.findByCandidateId(candidateId).stream()
                .filter(enrichment -> enrichment.getStatus() == EnrichmentStatus.COMPLETED)
                .max(Comparator.comparing(ResumeEnrichment::getUpdatedAt))
                .map(this::toSnapshot);
    }

    private ProfileCompletenessEnrichmentSnapshot toSnapshot(ResumeEnrichment enrichment) {
        return new ProfileCompletenessEnrichmentSnapshot(
                !enrichment.getSkills().isEmpty(),
                !enrichment.getExperiences().isEmpty() || !enrichment.getTitles().isEmpty(),
                enrichment.getReviewStatus() == EnrichmentReviewStatus.ACCEPTED);
    }
}
