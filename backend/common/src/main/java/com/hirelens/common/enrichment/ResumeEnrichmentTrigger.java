package com.hirelens.common.enrichment;

/** Fired after a resume is successfully parsed; failures must not affect parsing. */
public interface ResumeEnrichmentTrigger {

    void onResumeParsed(Long resumeId, Long candidateId);
}
