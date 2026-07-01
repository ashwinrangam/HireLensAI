package com.hirelens.search.matching.engine.scorer;

import com.hirelens.jobs.entity.Job;
import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class SalaryMatchScorer implements FactorScorer {

    @Override
    public String factorName() {
        return "salary";
    }

    @Override
    public FactorScore score(MatchContext context) {
        Job job = context.job();
        BigDecimal expectation = context.salaryExpectation().orElse(null);

        if (job.getSalaryMin() == null && job.getSalaryMax() == null) {
            return new FactorScore(factorName(), 0.5, "Job has no salary range listed");
        }
        if (expectation == null) {
            return new FactorScore(factorName(), 0.55, "Candidate salary expectation not provided");
        }

        double raw = scoreExpectationAgainstRange(expectation, job.getSalaryMin(), job.getSalaryMax());
        String detail = buildDetail(expectation, job.getSalaryMin(), job.getSalaryMax(), raw);
        return new FactorScore(factorName(), raw, detail);
    }

    private double scoreExpectationAgainstRange(
            BigDecimal expectation, BigDecimal salaryMin, BigDecimal salaryMax) {
        if (salaryMin != null && salaryMax != null) {
            if (expectation.compareTo(salaryMin) >= 0 && expectation.compareTo(salaryMax) <= 0) {
                return 1.0;
            }
            if (expectation.compareTo(salaryMax) <= 0) {
                return 0.85;
            }
            if (expectation.compareTo(salaryMin) <= 0) {
                return 0.75;
            }
            BigDecimal overshoot = expectation.subtract(salaryMax);
            BigDecimal range = salaryMax.subtract(salaryMin).max(BigDecimal.ONE);
            double penalty = overshoot.divide(range, 4, java.math.RoundingMode.HALF_UP).doubleValue();
            return Math.max(0.1, 1.0 - penalty * 0.5);
        }
        if (salaryMax != null) {
            return expectation.compareTo(salaryMax) <= 0 ? 0.9 : 0.45;
        }
        return expectation.compareTo(salaryMin) >= 0 ? 0.85 : 0.4;
    }

    private String buildDetail(
            BigDecimal expectation, BigDecimal salaryMin, BigDecimal salaryMax, double raw) {
        if (raw >= 0.85) {
            return "Salary expectation aligns with the job range";
        }
        if (raw <= 0.45) {
            return "Salary expectation may exceed the listed job range";
        }
        return "Partial salary alignment (expectation vs job range)";
    }
}
