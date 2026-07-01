package com.hirelens.search.matching.engine.scorer;

import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.util.CosineSimilarityUtil;
import org.springframework.stereotype.Component;

@Component
public class VectorMatchScorer implements FactorScorer {

    @Override
    public String factorName() {
        return "vector";
    }

    @Override
    public FactorScore score(MatchContext context) {
        if (!context.hasVectorEmbeddings()) {
            return new FactorScore(factorName(), 0.5, "Semantic embedding comparison unavailable");
        }

        float[] candidateVector = context.candidateEmbedding().orElseThrow();
        float[] jobVector = context.jobEmbedding().orElseThrow();
        double cosine = CosineSimilarityUtil.cosineSimilarity(candidateVector, jobVector);
        double raw = (cosine + 1.0) / 2.0;
        int percentage = CosineSimilarityUtil.normalizeToPercentage(cosine);

        String detail =
                percentage >= 70
                        ? "Strong semantic profile similarity (" + percentage + "%)"
                        : percentage >= 45
                                ? "Moderate semantic profile similarity (" + percentage + "%)"
                                : "Low semantic profile similarity (" + percentage + "%)";
        return new FactorScore(factorName(), raw, detail);
    }
}
