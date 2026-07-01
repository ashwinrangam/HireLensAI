package com.hirelens.app.infrastructure.health;

import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.boot.actuate.health.Health;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Profile("docker")
public class InfrastructureHealthService {

    private final DataSource dataSource;
    private final StringRedisTemplate redisTemplate;
    private final OpenSearchHealthIndicator openSearchHealthIndicator;
    private final MinioHealthIndicator minioHealthIndicator;

    public InfrastructureHealthService(
            DataSource dataSource,
            StringRedisTemplate redisTemplate,
            OpenSearchHealthIndicator openSearchHealthIndicator,
            MinioHealthIndicator minioHealthIndicator) {
        this.dataSource = dataSource;
        this.redisTemplate = redisTemplate;
        this.openSearchHealthIndicator = openSearchHealthIndicator;
        this.minioHealthIndicator = minioHealthIndicator;
    }

    public Map<String, Object> checkAll() {
        Map<String, Object> results = new LinkedHashMap<>();
        results.put("postgres", postgresStatus());
        results.put("redis", redisStatus());
        results.put("opensearch", toStatusMap(openSearchHealthIndicator.health()));
        results.put("minio", toStatusMap(minioHealthIndicator.health()));
        return results;
    }

    private Map<String, Object> postgresStatus() {
        try (Connection connection = dataSource.getConnection()) {
            boolean valid = connection.isValid(2);
            return Map.of("status", valid ? "UP" : "DOWN", "database", connection.getCatalog());
        } catch (Exception ex) {
            return Map.of("status", "DOWN", "error", ex.getMessage());
        }
    }

    private Map<String, Object> redisStatus() {
        try {
            redisTemplate.opsForValue().set("hirelens:health-check", "ok");
            String value = redisTemplate.opsForValue().get("hirelens:health-check");
            return Map.of(
                    "status",
                    "ok".equals(value) ? "UP" : "DOWN",
                    "host",
                    System.getenv().getOrDefault("REDIS_HOST", "redis"));
        } catch (Exception ex) {
            return Map.of("status", "DOWN", "error", ex.getMessage());
        }
    }

    private Map<String, Object> toStatusMap(Health health) {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("status", health.getStatus().getCode());
        status.put("details", health.getDetails());
        return status;
    }
}
