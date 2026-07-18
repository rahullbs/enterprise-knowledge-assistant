package com.enterprise.knowledge.storage;

import java.io.InputStream;

public interface StorageService {

    void upload(StorageObject object);

    InputStream download(String key);

    void delete(String key);

    record StorageObject(String key, String contentType, long contentLength, InputStream content) { }
}
