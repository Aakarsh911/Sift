package dev.sift.ingestion.service;

import dev.sift.common.event.DocumentIngestedEvent;
import dev.sift.ingestion.chunking.DocumentChunker;
import dev.sift.ingestion.extraction.TextExtractor;
import java.util.List;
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
    private final TextExtractor textExtractor;
    private final DocumentChunker documentChunker;

    public IngestionService(S3Client s3Client, TextExtractor textExtractor, DocumentChunker documentChunker) {
        this.s3Client = s3Client;
        this.textExtractor = textExtractor;
        this.documentChunker = documentChunker;
    }

    public void ingest(DocumentIngestedEvent event) {
        byte[] content = download(event);
        log.info("Downloaded {} bytes for {}", content.length, event.filename());

        String text = textExtractor.extract(content);
        List<String> chunks = documentChunker.chunk(text);
        log.info("Extracted {} characters into {} chunks for {}", text.length(), chunks.size(), event.filename());

        // TODO: embed the chunks and store them.
    }

    private byte[] download(DocumentIngestedEvent event) {
        var request = GetObjectRequest.builder()
                .bucket(event.bucketName())
                .key(event.objectKey())
                .build();
        return s3Client.getObjectAsBytes(request).asByteArray();
    }
}
