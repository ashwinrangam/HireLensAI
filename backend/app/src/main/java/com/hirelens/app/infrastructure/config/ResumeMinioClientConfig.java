package com.hirelens.app.infrastructure.config;

import com.hirelens.candidate.config.ResumeStorageProperties;
import io.minio.MinioClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "hirelens.resume.storage", name = "type", havingValue = "minio")
public class ResumeMinioClientConfig {

    @Bean
    @ConditionalOnMissingBean(MinioClient.class)
    public MinioClient resumeMinioClient(ResumeStorageProperties properties) {
        ResumeStorageProperties.Storage storage = properties.getStorage();
        return MinioClient.builder()
                .endpoint(storage.getMinioEndpoint())
                .credentials(storage.getMinioAccessKey(), storage.getMinioSecretKey())
                .build();
    }
}
