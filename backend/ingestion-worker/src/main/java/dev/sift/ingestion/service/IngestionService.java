package dev.sift.ingestion.service;

import dev.sift.common.event.DocumentIngestedEvent;
import dev.sift.ingestion.chunking.DocumentChunker;
import dev.sift.ingestion.embedding.EmbeddingService;
import dev.sift.ingestion.extraction.TextExtractor;
import dev.sift.ingestion.repository.DocumentChunkRepository;
import dev.sift.ingestion.repository.DocumentStatusRepository;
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
    private final EmbeddingService embeddingService;
    private final DocumentChunkRepository chunkRepository;
    private final DocumentStatusRepository statusRepository;

    public IngestionService(
            S3Client s3Client,
            TextExtractor textExtractor,
            DocumentChunker documentChunker,
            EmbeddingService embeddingService,
            DocumentChunkRepository chunkRepository,
            DocumentStatusRepository statusRepository) {
        this.s3Client = s3Client;
        this.textExtractor = textExtractor;
        this.documentChunker = documentChunker;
        this.embeddingService = embeddingService;
        this.chunkRepository = chunkRepository;
        this.statusRepository = statusRepository;
    }

    public void ingest(DocumentIngestedEvent event) {
        statusRepository.updateStatus(event.documentId(), "PROCESSING");
        try {
            byte[] content = download(event);
            log.info("Downloaded {} bytes for {}", content.length, event.filename());

            String text = textExtractor.extract(content);
            List<String> chunks = documentChunker.chunk(text);
            log.info("Extracted {} characters into {} chunks for {}", text.length(), chunks.size(), event.filename());

            List<float[]> embeddings = embeddingService.embed(chunks);
            chunkRepository.replaceChunks(event.documentId(), chunks, embeddings);

            statusRepository.updateStatus(event.documentId(), "READY");
            log.info("Stored {} chunks for {}", chunks.size(), event.filename());
        } catch (RuntimeException e) {
            statusRepository.updateStatus(event.documentId(), "FAILED");
            log.error("Ingestion failed for {}", event.filename(), e);
        }
    }

    private byte[] download(DocumentIngestedEvent event) {
        var request = GetObjectRequest.builder()
                .bucket(event.bucketName())
                .key(event.objectKey())
                .build();
        return s3Client.getObjectAsBytes(request).asByteArray();
    }
}
