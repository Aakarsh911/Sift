package dev.sift.api.service;

import dev.sift.api.config.StorageProperties;
import dev.sift.api.entity.Document;
import dev.sift.api.kafka.DocumentEvents;
import dev.sift.api.repository.DocumentRepository;
import dev.sift.common.dto.DocumentDto;
import dev.sift.common.event.DocumentIngestedEvent;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class DocumentService {

    private static final String STATUS_UPLOADED = "UPLOADED";

    private final S3Client s3Client;
    private final DocumentRepository documentRepository;
    private final StorageProperties storage;
    private final DocumentEvents documentEvents;

    public DocumentService(
            S3Client s3Client,
            DocumentRepository documentRepository,
            StorageProperties storage,
            DocumentEvents documentEvents) {
        this.s3Client = s3Client;
        this.documentRepository = documentRepository;
        this.storage = storage;
        this.documentEvents = documentEvents;
    }

    public DocumentDto upload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }

        ensureBucketExists();

        UUID id = UUID.randomUUID();
        String filename = sanitizeFilename(file.getOriginalFilename());
        String objectKey = id + "/" + filename;
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
        String bucket = storage.bucket();

        putObject(file, bucket, objectKey, contentType);

        OffsetDateTime now = OffsetDateTime.now();
        Document document = new Document();
        document.setId(id);
        document.setFilename(filename);
        document.setContentType(contentType);
        document.setSize(file.getSize());
        document.setBucketName(bucket);
        document.setObjectKey(objectKey);
        document.setStatus(STATUS_UPLOADED);
        document.setCreatedAt(now);
        document.setUpdatedAt(now);

        Document saved = documentRepository.save(document);
        documentEvents.publishIngested(new DocumentIngestedEvent(
                saved.getId(),
                saved.getBucketName(),
                saved.getObjectKey(),
                saved.getFilename(),
                saved.getContentType()));
        return toDto(saved);
    }

    private void ensureBucketExists() {
        String bucket = storage.bucket();
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
        }
    }

    private void putObject(MultipartFile file, String bucket, String objectKey, String contentType) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(objectKey)
                .contentType(contentType)
                .build();
        try {
            s3Client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String sanitizeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "upload.bin";
        }
        String name = originalFilename.replace('\\', '/');
        int lastSlash = name.lastIndexOf('/');
        if (lastSlash >= 0) {
            name = name.substring(lastSlash + 1);
        }
        return name.isBlank() ? "upload.bin" : name;
    }

    private static DocumentDto toDto(Document document) {
        return new DocumentDto(
                document.getId(),
                document.getFilename(),
                document.getContentType(),
                document.getSize(),
                document.getStatus(),
                document.getCreatedAt(),
                document.getUpdatedAt());
    }
}
