package com.enterprise.knowledge.storage;

import com.enterprise.knowledge.config.ApplicationProperties;
import com.enterprise.knowledge.exception.StorageException;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import org.springframework.stereotype.Service;

@Service
public class AmazonS3StorageService implements StorageService {

    private final S3Client s3Client;
    private final String bucket;

    public AmazonS3StorageService(S3Client s3Client, ApplicationProperties applicationProperties) {
        this.s3Client = s3Client;
        this.bucket = applicationProperties.storage().bucket();
    }

    @Override
    public void upload(StorageObject object) {
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(object.key())
                    .contentType(object.contentType())
                    .contentLength(object.contentLength())
                    .build();
            s3Client.putObject(request, RequestBody.fromInputStream(object.content(), object.contentLength()));
        } catch (SdkException exception) {
            throw new StorageException("Unable to store the uploaded document.", exception);
        }
    }

    @Override
    public java.io.InputStream download(String key) {
        try {
            return s3Client.getObject(GetObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (SdkException exception) {
            throw new StorageException("Unable to retrieve the uploaded document.", exception);
        }
    }

    @Override
    public void delete(String key) {
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (SdkException exception) {
            throw new StorageException("Unable to remove an uncommitted document object.", exception);
        }
    }
}
