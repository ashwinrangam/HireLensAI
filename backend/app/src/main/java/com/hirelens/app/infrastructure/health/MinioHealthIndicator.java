package com.hirelens.app.infrastructure.health;

import com.hirelens.app.infrastructure.config.InfrastructureProperties;
import io.minio.BucketExistsArgs;
import io.minio.MinioClient;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component("minio")
@Profile("docker")
public class MinioHealthIndicator implements HealthIndicator {

    private final MinioClient minioClient;
    private final InfrastructureProperties properties;

    public MinioHealthIndicator(MinioClient minioClient, InfrastructureProperties properties) {
        this.minioClient = minioClient;
        this.properties = properties;
    }

    @Override
    public Health health() {
        String bucket = properties.getMinio().getBucket();
        try {
            boolean bucketExists =
                    minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());

            if (!bucketExists) {
                return Health.down()
                        .withDetail("bucket", bucket)
                        .withDetail("reason", "Bucket does not exist")
                        .build();
            }

            return Health.up()
                    .withDetail("endpoint", properties.getMinio().getEndpoint())
                    .withDetail("bucket", bucket)
                    .build();
        } catch (Exception ex) {
            return Health.down(ex)
                    .withDetail("endpoint", properties.getMinio().getEndpoint())
                    .withDetail("bucket", bucket)
                    .build();
        }
    }
}
