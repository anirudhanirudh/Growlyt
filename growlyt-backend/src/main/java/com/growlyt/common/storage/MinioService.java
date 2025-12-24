package com.growlyt.common.storage;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.config.MinioConfig;
import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Bucket;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.StreamSupport;

/**
 * Service for MinIO object storage operations.
 * Provides S3-compatible file upload, download, and management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    // Maximum file sizes by type
    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final long MAX_VIDEO_SIZE = 500 * 1024 * 1024; // 500 MB
    private static final long MAX_DOCUMENT_SIZE = 50 * 1024 * 1024; // 50 MB
    private static final long MAX_DEFAULT_SIZE = 100 * 1024 * 1024; // 100 MB

    // Allowed content types
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/svg+xml"
    );
    private static final Set<String> ALLOWED_VIDEO_TYPES = Set.of(
            "video/mp4", "video/webm", "video/quicktime"
    );
    private static final Set<String> ALLOWED_DOCUMENT_TYPES = Set.of(
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain", "text/csv"
    );

    /**
     * Initialize required buckets on application startup.
     */
    @PostConstruct
    public void initializeBuckets() {
        try {
            createBucketIfNotExists(minioConfig.getBucket().getAssets());
            createBucketIfNotExists(minioConfig.getBucket().getUploads());
            createBucketIfNotExists(minioConfig.getBucket().getBackups());
            log.info("MinIO buckets initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize MinIO buckets: {}", e.getMessage(), e);
        }
    }

    /**
     * Create a bucket if it doesn't exist.
     */
    public void createBucketIfNotExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );
            if (!exists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(bucketName).build()
                );
                log.info("Created bucket: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("Failed to create bucket {}: {}", bucketName, e.getMessage(), e);
            throw new BusinessException("STORAGE_ERROR", "Failed to create storage bucket: " + bucketName);
        }
    }

    /**
     * Upload a file from MultipartFile.
     *
     * @param bucket      Target bucket name
     * @param objectName  Object key (path within bucket)
     * @param file        MultipartFile to upload
     * @return Object URL or path
     */
    public String uploadFile(String bucket, String objectName, MultipartFile file) {
        validateFile(file);

        try (InputStream inputStream = file.getInputStream()) {
            return uploadFile(bucket, objectName, inputStream,
                    file.getSize(), file.getContentType());
        } catch (Exception e) {
            log.error("Failed to upload file {}/{}: {}", bucket, objectName, e.getMessage(), e);
            throw new BusinessException("STORAGE_UPLOAD_FAILED", "Failed to upload file: " + e.getMessage());
        }
    }

    /**
     * Upload a file from InputStream.
     *
     * @param bucket       Target bucket name
     * @param objectName   Object key (path within bucket)
     * @param inputStream  File input stream
     * @param size         File size in bytes
     * @param contentType  MIME content type
     * @return Object path
     */
    public String uploadFile(String bucket, String objectName, InputStream inputStream,
                             long size, String contentType) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(inputStream, size, -1)
                            .contentType(contentType != null ? contentType : "application/octet-stream")
                            .build()
            );

            log.info("Uploaded file: {}/{} ({} bytes)", bucket, objectName, size);
            return objectName;
        } catch (Exception e) {
            log.error("Failed to upload file {}/{}: {}", bucket, objectName, e.getMessage(), e);
            throw new BusinessException("STORAGE_UPLOAD_FAILED", "Failed to upload file: " + e.getMessage());
        }
    }

    /**
     * Upload file with auto-generated unique name.
     *
     * @param bucket Target bucket name
     * @param folder Folder path within bucket
     * @param file   MultipartFile to upload
     * @return Generated object path
     */
    public String uploadFileWithUniqueName(String bucket, String folder, MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String uniqueName = UUID.randomUUID().toString() + extension;
        String objectName = folder.endsWith("/") ? folder + uniqueName : folder + "/" + uniqueName;

        return uploadFile(bucket, objectName, file);
    }

    /**
     * Download a file from storage.
     *
     * @param bucket     Source bucket name
     * @param objectName Object key
     * @return InputStream of the file
     */
    public InputStream downloadFile(String bucket, String objectName) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to download file {}/{}: {}", bucket, objectName, e.getMessage(), e);
            throw new BusinessException("STORAGE_DOWNLOAD_FAILED", "Failed to download file: " + objectName);
        }
    }

    /**
     * Get file as byte array.
     *
     * @param bucket     Source bucket name
     * @param objectName Object key
     * @return File content as bytes
     */
    public byte[] downloadFileAsBytes(String bucket, String objectName) {
        try (InputStream stream = downloadFile(bucket, objectName)) {
            return stream.readAllBytes();
        } catch (Exception e) {
            log.error("Failed to download file as bytes {}/{}: {}", bucket, objectName, e.getMessage(), e);
            throw new BusinessException("STORAGE_DOWNLOAD_FAILED", "Failed to download file: " + objectName);
        }
    }

    /**
     * Generate a pre-signed URL for temporary access.
     *
     * @param bucket        Source bucket name
     * @param objectName    Object key
     * @param expirySeconds URL expiration time in seconds
     * @return Pre-signed URL
     */
    public String getPresignedUrl(String bucket, String objectName, int expirySeconds) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucket)
                            .object(objectName)
                            .expiry(expirySeconds, TimeUnit.SECONDS)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to generate presigned URL for {}/{}: {}", bucket, objectName, e.getMessage(), e);
            throw new BusinessException("STORAGE_URL_FAILED", "Failed to generate access URL");
        }
    }

    /**
     * Generate a pre-signed URL for upload.
     *
     * @param bucket        Target bucket name
     * @param objectName    Object key
     * @param expirySeconds URL expiration time in seconds
     * @return Pre-signed upload URL
     */
    public String getPresignedUploadUrl(String bucket, String objectName, int expirySeconds) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(bucket)
                            .object(objectName)
                            .expiry(expirySeconds, TimeUnit.SECONDS)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to generate presigned upload URL for {}/{}: {}",
                    bucket, objectName, e.getMessage(), e);
            throw new BusinessException("STORAGE_URL_FAILED", "Failed to generate upload URL");
        }
    }

    /**
     * Delete a file from storage.
     *
     * @param bucket     Source bucket name
     * @param objectName Object key
     */
    public void deleteFile(String bucket, String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );
            log.info("Deleted file: {}/{}", bucket, objectName);
        } catch (Exception e) {
            log.error("Failed to delete file {}/{}: {}", bucket, objectName, e.getMessage(), e);
            throw new BusinessException("STORAGE_DELETE_FAILED", "Failed to delete file: " + objectName);
        }
    }

    /**
     * Delete multiple files from storage.
     *
     * @param bucket      Source bucket name
     * @param objectNames List of object keys to delete
     */
    public void deleteFiles(String bucket, List<String> objectNames) {
        try {
            List<DeleteObject> deleteObjects = objectNames.stream()
                    .map(DeleteObject::new)
                    .toList();

            minioClient.removeObjects(
                    RemoveObjectsArgs.builder()
                            .bucket(bucket)
                            .objects(deleteObjects)
                            .build()
            ).forEach(result -> {
                try {
                    result.get();
                } catch (Exception e) {
                    log.warn("Error deleting object: {}", e.getMessage());
                }
            });

            log.info("Deleted {} files from bucket {}", objectNames.size(), bucket);
        } catch (Exception e) {
            log.error("Failed to delete files from {}: {}", bucket, e.getMessage(), e);
            throw new BusinessException("STORAGE_DELETE_FAILED", "Failed to delete files");
        }
    }

    /**
     * Check if a file exists in storage.
     *
     * @param bucket     Source bucket name
     * @param objectName Object key
     * @return true if file exists
     */
    public boolean fileExists(String bucket, String objectName) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get file metadata.
     *
     * @param bucket     Source bucket name
     * @param objectName Object key
     * @return File metadata
     */
    public FileMetadata getFileMetadata(String bucket, String objectName) {
        try {
            StatObjectResponse stat = minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );

            return FileMetadata.builder()
                    .bucket(bucket)
                    .objectName(objectName)
                    .size(stat.size())
                    .contentType(stat.contentType())
                    .etag(stat.etag())
                    .lastModified(stat.lastModified().toInstant())
                    .userMetadata(stat.userMetadata())
                    .build();
        } catch (Exception e) {
            log.error("Failed to get metadata for {}/{}: {}", bucket, objectName, e.getMessage(), e);
            throw new BusinessException("STORAGE_METADATA_FAILED", "Failed to get file metadata");
        }
    }

    /**
     * List files in a bucket with optional prefix filter.
     *
     * @param bucket Source bucket name
     * @param prefix Optional prefix to filter results
     * @return List of file metadata
     */
    public List<FileMetadata> listFiles(String bucket, String prefix) {
        try {
            ListObjectsArgs.Builder builder = ListObjectsArgs.builder()
                    .bucket(bucket)
                    .recursive(true);

            if (prefix != null && !prefix.isEmpty()) {
                builder.prefix(prefix);
            }

            Iterable<Result<Item>> results = minioClient.listObjects(builder.build());

            return StreamSupport.stream(results.spliterator(), false)
                    .map(result -> {
                        try {
                            Item item = result.get();
                            return FileMetadata.builder()
                                    .bucket(bucket)
                                    .objectName(item.objectName())
                                    .size(item.size())
                                    .etag(item.etag())
                                    .lastModified(item.lastModified().toInstant())
                                    .isDirectory(item.isDir())
                                    .build();
                        } catch (Exception e) {
                            log.warn("Error listing object: {}", e.getMessage());
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .toList();
        } catch (Exception e) {
            log.error("Failed to list files in {}: {}", bucket, e.getMessage(), e);
            throw new BusinessException("STORAGE_LIST_FAILED", "Failed to list files");
        }
    }

    /**
     * Copy a file within or between buckets.
     *
     * @param sourceBucket      Source bucket name
     * @param sourceObject      Source object key
     * @param destinationBucket Destination bucket name
     * @param destinationObject Destination object key
     */
    public void copyFile(String sourceBucket, String sourceObject,
                         String destinationBucket, String destinationObject) {
        try {
            minioClient.copyObject(
                    CopyObjectArgs.builder()
                            .bucket(destinationBucket)
                            .object(destinationObject)
                            .source(
                                    CopySource.builder()
                                            .bucket(sourceBucket)
                                            .object(sourceObject)
                                            .build()
                            )
                            .build()
            );

            log.info("Copied file from {}/{} to {}/{}",
                    sourceBucket, sourceObject, destinationBucket, destinationObject);
        } catch (Exception e) {
            log.error("Failed to copy file: {}", e.getMessage(), e);
            throw new BusinessException("STORAGE_COPY_FAILED", "Failed to copy file");
        }
    }

    /**
     * List all buckets.
     *
     * @return List of bucket names
     */
    public List<String> listBuckets() {
        try {
            return minioClient.listBuckets().stream()
                    .map(Bucket::name)
                    .toList();
        } catch (Exception e) {
            log.error("Failed to list buckets: {}", e.getMessage(), e);
            throw new BusinessException("STORAGE_LIST_FAILED", "Failed to list buckets");
        }
    }

    /**
     * Validate file before upload.
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("INVALID_FILE", "File is empty or null");
        }

        String contentType = file.getContentType();
        long size = file.getSize();

        // Check file size based on content type
        if (ALLOWED_IMAGE_TYPES.contains(contentType)) {
            if (size > MAX_IMAGE_SIZE) {
                throw new BusinessException("FILE_TOO_LARGE",
                        "Image size exceeds maximum allowed " + (MAX_IMAGE_SIZE / 1024 / 1024) + " MB");
            }
        } else if (ALLOWED_VIDEO_TYPES.contains(contentType)) {
            if (size > MAX_VIDEO_SIZE) {
                throw new BusinessException("FILE_TOO_LARGE",
                        "Video size exceeds maximum allowed " + (MAX_VIDEO_SIZE / 1024 / 1024) + " MB");
            }
        } else if (ALLOWED_DOCUMENT_TYPES.contains(contentType)) {
            if (size > MAX_DOCUMENT_SIZE) {
                throw new BusinessException("FILE_TOO_LARGE",
                        "Document size exceeds maximum allowed " + (MAX_DOCUMENT_SIZE / 1024 / 1024) + " MB");
            }
        } else {
            if (size > MAX_DEFAULT_SIZE) {
                throw new BusinessException("FILE_TOO_LARGE",
                        "File size exceeds maximum allowed " + (MAX_DEFAULT_SIZE / 1024 / 1024) + " MB");
            }
        }
    }

    /**
     * Extract file extension from filename.
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex >= 0 ? filename.substring(lastDotIndex) : "";
    }

    /**
     * Get the assets bucket name.
     */
    public String getAssetsBucket() {
        return minioConfig.getBucket().getAssets();
    }

    /**
     * Get the uploads bucket name.
     */
    public String getUploadsBucket() {
        return minioConfig.getBucket().getUploads();
    }

    /**
     * Get the backups bucket name.
     */
    public String getBackupsBucket() {
        return minioConfig.getBucket().getBackups();
    }

    /**
     * Build a public URL for an object.
     * This assumes the bucket has public read access or the URL is served through a CDN/proxy.
     *
     * @param bucket     Bucket name
     * @param objectName Object key
     * @return Public URL
     */
    public String getPublicUrl(String bucket, String objectName) {
        String endpoint = minioConfig.getEndpoint();
        // Remove trailing slash from endpoint if present
        if (endpoint.endsWith("/")) {
            endpoint = endpoint.substring(0, endpoint.length() - 1);
        }
        return String.format("%s/%s/%s", endpoint, bucket, objectName);
    }

    /**
     * Get the MinIO endpoint URL.
     */
    public String getEndpoint() {
        return minioConfig.getEndpoint();
    }
}
