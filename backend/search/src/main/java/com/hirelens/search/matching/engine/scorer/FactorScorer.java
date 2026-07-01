package com.hirelens.search.matching.engine.scorer;

import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;

public interface FactorScorer {

    String factorName();

    FactorScore score(MatchContext context);
}
