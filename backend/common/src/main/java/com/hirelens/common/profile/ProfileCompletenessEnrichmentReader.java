package com.hirelens.common.profile;

import java.util.Optional;

public interface ProfileCompletenessEnrichmentReader {

    Optional<ProfileCompletenessEnrichmentSnapshot> findByCandidateId(Long candidateId);
}
