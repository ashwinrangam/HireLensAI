package com.hirelens.integration.ats.model;

import com.hirelens.integration.ats.AtsProvider;

public record AtsConnectionContext(
        Long id, AtsProvider provider, Long employerId, Long companyId, AtsCredentials credentials) {}
