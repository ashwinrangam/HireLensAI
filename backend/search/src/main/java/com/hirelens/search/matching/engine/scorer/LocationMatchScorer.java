package com.hirelens.search.matching.engine.scorer;

import com.hirelens.jobs.entity.RemoteStatus;
import com.hirelens.search.matching.engine.FactorScore;
import com.hirelens.search.matching.engine.MatchContext;
import com.hirelens.search.matching.engine.MatchingTextUtil;
import org.springframework.stereotype.Component;

@Component
public class LocationMatchScorer implements FactorScorer {

    @Override
    public String factorName() {
        return "location";
    }

    @Override
    public FactorScore score(MatchContext context) {
        if (context.job().getRemoteStatus() == RemoteStatus.REMOTE) {
            return new FactorScore(factorName(), 1.0, "Job is fully remote");
        }

        String candidateLocation = context.candidate().getLocation();
        String jobLocation = context.job().getLocation();

        if (candidateLocation == null || candidateLocation.isBlank()) {
            return new FactorScore(factorName(), 0.4, "Candidate location not specified");
        }
        if (jobLocation == null || jobLocation.isBlank()) {
            return new FactorScore(factorName(), 0.5, "Job location not specified");
        }

        boolean matches =
                MatchingTextUtil.containsToken(jobLocation, candidateLocation)
                        || MatchingTextUtil.containsToken(candidateLocation, jobLocation);
        double raw = matches ? 1.0 : 0.2;
        String detail =
                matches
                        ? "Location preference aligns with the job"
                        : "Location may require relocation";
        return new FactorScore(factorName(), raw, detail);
    }
}
