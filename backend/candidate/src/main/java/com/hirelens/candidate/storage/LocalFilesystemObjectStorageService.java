package com.hirelens.candidate.storage;

import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.exception.ObjectStorageException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(
        prefix = "hirelens.resume.storage",
        name = "type",
        havingValue = "local",
        matchIfMissing = true)
public class LocalFilesystemObjectStorageService implements ObjectStorageService {

    private static final Logger log =
            LoggerFactory.getLogger(LocalFilesystemObjectStorageService.class);

    private final Path basePath;

    public LocalFilesystemObjectStorageService(ResumeStorageProperties properties) {
        this.basePath = Path.of(properties.getStorage().getLocalBasePath()).toAbsolutePath();
    }

    @Override
    public StoredObjectReference upload(
            String objectKey, InputStream content, long contentLength, String contentType) {
        try {
            Path target = resolveObjectPath(objectKey);
            Files.createDirectories(target.getParent());
            Files.copy(content, target);
            log.debug("Stored resume object at {}", target);
            return new StoredObjectReference(objectKey, target.toString());
        } catch (IOException ex) {
            throw new ObjectStorageException("Failed to store resume file", ex);
        }
    }

    @Override
    public void delete(String objectKey) {
        try {
            Files.deleteIfExists(resolveObjectPath(objectKey));
        } catch (IOException ex) {
            throw new ObjectStorageException("Failed to delete resume file", ex);
        }
    }

    @Override
    public byte[] download(String objectKey) {
        try {
            Path target = resolveObjectPath(objectKey);
            if (!Files.exists(target)) {
                throw new ObjectStorageException("Resume object not found: " + objectKey);
            }
            return Files.readAllBytes(target);
        } catch (IOException ex) {
            throw new ObjectStorageException("Failed to download resume file", ex);
        }
    }

    private Path resolveObjectPath(String objectKey) {
        Path resolved = basePath.resolve(objectKey).normalize();
        if (!resolved.startsWith(basePath)) {
            throw new ObjectStorageException("Invalid object key");
        }
        return resolved;
    }
}
