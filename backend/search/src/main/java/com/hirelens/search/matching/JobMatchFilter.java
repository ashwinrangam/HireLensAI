package com.hirelens.search.matching;

import com.hirelens.jobs.entity.RemoteStatus;
import java.math.BigDecimal;
import java.util.List;

public record JobMatchFilter(
        String location,
        RemoteStatus remote,
        BigDecimal salaryMin,
        List<String> skills,
        String experienceLevel) {

    public static JobMatchFilter empty() {
        return new JobMatchFilter(null, null, null, List.of(), null);
    }

    public boolean hasFilters() {
        return (location != null && !location.isBlank())
                || remote != null
                || salaryMin != null
                || (skills != null && !skills.isEmpty())
                || (experienceLevel != null && !experienceLevel.isBlank());
    }
}
