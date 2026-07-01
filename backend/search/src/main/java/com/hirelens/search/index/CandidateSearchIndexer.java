package com.hirelens.search.index;

import com.hirelens.search.embedding.model.CandidateProfileText;
import com.hirelens.search.embedding.model.EmbeddingResult;

public interface CandidateSearchIndexer {

    void indexCandidate(CandidateProfileText profileText, EmbeddingResult embeddingResult);
}
