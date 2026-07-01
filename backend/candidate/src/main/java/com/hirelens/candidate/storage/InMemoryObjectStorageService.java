package com.hirelens.candidate.storage;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "hirelens.resume.storage", name = "type", havingValue = "in-memory")
public class InMemoryObjectStorageService implements ObjectStorageService {

    private final Map<String, byte[]> objects = new ConcurrentHashMap<>();

    @Override
    public StoredObjectReference upload(
            String objectKey, InputStream content, long contentLength, String contentType) {
        try {
            objects.put(objectKey, content.readAllBytes());
            return new StoredObjectReference(objectKey, "in-memory://" + objectKey);
        } catch (Exception ex) {
            throw new com.hirelens.candidate.exception.ObjectStorageException(
                    "Failed to store resume in memory", ex);
        }
    }

    @Override
    public void delete(String objectKey) {
        objects.remove(objectKey);
    }

    @Override
    public byte[] download(String objectKey) {
        byte[] bytes = objects.get(objectKey);
        if (bytes == null) {
            throw new com.hirelens.candidate.exception.ObjectStorageException(
                    "Resume object not found: " + objectKey);
        }
        return bytes;
    }

    public boolean exists(String objectKey) {
        return objects.containsKey(objectKey);
    }

    public InputStream read(String objectKey) {
        byte[] bytes = objects.get(objectKey);
        if (bytes == null) {
            return null;
        }
        return new ByteArrayInputStream(bytes);
    }
}
