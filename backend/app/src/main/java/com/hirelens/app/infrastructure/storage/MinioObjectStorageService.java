package com.hirelens.app.infrastructure.storage;

import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.exception.ObjectStorageException;
import com.hirelens.candidate.storage.ObjectStorageService;
import com.hirelens.candidate.storage.StoredObjectReference;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "hirelens.resume.storage", name = "type", havingValue = "minio")
public class MinioObjectStorageService implements ObjectStorageService {

    private static final Logger log = LoggerFactory.getLogger(MinioObjectStorageService.class);

    private final MinioClient minioClient;
    private final ResumeStorageProperties properties;

    public MinioObjectStorageService(MinioClient minioClient, ResumeStorageProperties properties) {
        this.minioClient = minioClient;
        this.properties = properties;
        ensureBucketExists();
    }

    @Override
    public StoredObjectReference upload(
            String objectKey, InputStream content, long contentLength, String contentType) {
        String bucket = properties.getStorage().getMinioBucket();
        try {
            minioClient.putObject(
                    PutObjectArgs.builder().bucket(bucket).object(objectKey).stream(
                                    content, contentLength, -1)
                            .contentType(contentType)
                            .build());
            String location = bucket + "/" + objectKey;
            log.debug("Stored resume object in MinIO at {}", location);
            return new StoredObjectReference(objectKey, location);
        } catch (Exception ex) {
            throw new ObjectStorageException("Failed to store resume in object storage", ex);
        }
    }

    @Override
    public void delete(String objectKey) {
        String bucket = properties.getStorage().getMinioBucket();
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder().bucket(bucket).object(objectKey).build());
        } catch (Exception ex) {
            throw new ObjectStorageException("Failed to delete resume from object storage", ex);
        }
    }

    @Override
    public byte[] download(String objectKey) {
        String bucket = properties.getStorage().getMinioBucket();
        try (InputStream stream =
                minioClient.getObject(
                        GetObjectArgs.builder().bucket(bucket).object(objectKey).build())) {
            return stream.readAllBytes();
        } catch (Exception ex) {
            throw new ObjectStorageException("Failed to download resume from object storage", ex);
        }
    }

    private void ensureBucketExists() {
        String bucket = properties.getStorage().getMinioBucket();
        try {
            boolean exists =
                    minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("Created MinIO bucket: {}", bucket);
            }
        } catch (Exception ex) {
            log.warn("Could not verify MinIO bucket {}: {}", bucket, ex.getMessage());
        }
    }
}
