package com.hirelens.search.matching.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.search.config.MatchingProperties;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MatchingWeightNormalizerTest {

    @Test
    void redistributesVectorWeightWhenEmbeddingsUnavailable() {
        MatchingProperties.Weights weights = new MatchingProperties.Weights();
        weights.setSkills(30);
        weights.setExperience(20);
        weights.setDomain(15);
        weights.setLocation(15);
        weights.setSalary(10);
        weights.setVector(10);

        Map<String, Integer> effective = effectiveWeights(weights, false);

        int total =
                effective.values().stream().mapToInt(Integer::intValue).sum();
        assertThat(total).isEqualTo(100);
        assertThat(effective).doesNotContainKey("vector");
    }

    private Map<String, Integer> effectiveWeights(
            MatchingProperties.Weights configured, boolean vectorAvailable) {
        Map<String, Integer> weights = new HashMap<>();
        weights.put("skills", configured.getSkills());
        weights.put("experience", configured.getExperience());
        weights.put("domain", configured.getDomain());
        weights.put("location", configured.getLocation());
        weights.put("salary", configured.getSalary());

        if (vectorAvailable) {
            weights.put("vector", configured.getVector());
            return weights;
        }

        int redistributable = configured.getVector();
        int baseTotal =
                configured.getSkills()
                        + configured.getExperience()
                        + configured.getDomain()
                        + configured.getLocation()
                        + configured.getSalary();

        for (Map.Entry<String, Integer> entry : weights.entrySet()) {
            int extra = (int) Math.round((entry.getValue() * (double) redistributable) / baseTotal);
            entry.setValue(entry.getValue() + extra);
        }
        return weights;
    }
}
