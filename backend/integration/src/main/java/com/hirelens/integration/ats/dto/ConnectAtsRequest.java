package com.hirelens.integration.ats.dto;

import com.hirelens.integration.ats.AtsProvider;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record ConnectAtsRequest(
        @NotNull AtsProvider provider,
        String displayName,
        @NotEmpty Map<String, String> credentials) {}
