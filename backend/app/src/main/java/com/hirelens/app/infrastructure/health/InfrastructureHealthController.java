package com.hirelens.app.infrastructure.health;

import com.hirelens.common.model.ApiResponse;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("docker")
@RequestMapping("/api/v1/health")
public class InfrastructureHealthController {

    private final InfrastructureHealthService healthService;

    public InfrastructureHealthController(InfrastructureHealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/infrastructure")
    public ApiResponse<Map<String, Object>> infrastructure() {
        Map<String, Object> checks = healthService.checkAll();
        boolean allUp =
                checks.values().stream()
                        .filter(Map.class::isInstance)
                        .map(entry -> (Map<?, ?>) entry)
                        .allMatch(details -> "UP".equals(String.valueOf(details.get("status"))));

        if (allUp) {
            return ApiResponse.ok("All infrastructure services are reachable", checks);
        }
        return new ApiResponse<>(
                false, "One or more infrastructure services are unavailable", checks);
    }
}
