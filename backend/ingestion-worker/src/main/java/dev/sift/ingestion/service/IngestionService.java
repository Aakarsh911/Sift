package dev.sift.ingestion.service;

import dev.sift.common.event.DocumentIngestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

/** Coordinates text extraction, chunking, embedding, and storage for one document. */
@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final S3Client s3Client;

    public IngestionService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public void ingest(DocumentIngestedEvent event) {
        byte[] content = download(event);
        log.info("Downloaded {} bytes for {}", content.length, event.filename());
        // TODO: extract text, chunk, embed, and store.
    }

    private byte[] download(DocumentIngestedEvent event) {
        var request = GetObjectRequest.builder()
                .bucket(event.bucketName())
                .key(event.objectKey())
                .build();
        return s3Client.getObjectAsBytes(request).asByteArray();
    }
}
