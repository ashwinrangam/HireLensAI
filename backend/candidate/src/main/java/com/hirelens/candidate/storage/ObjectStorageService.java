package com.hirelens.candidate.storage;

import java.io.InputStream;

public interface ObjectStorageService {

    StoredObjectReference upload(
            String objectKey, InputStream content, long contentLength, String contentType);

    byte[] download(String objectKey);

    void delete(String objectKey);
}
