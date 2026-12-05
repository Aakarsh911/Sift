package dev.sift.api.service;

/** Application services for document metadata and upload coordination. */
public class DocumentService {

    /*
     * AFTER S3Client @Bean exists:
     *
     * @Service
     * public class DocumentService {
     *
     *     private final S3Client s3Client;
     *     private final DocumentRepository documentRepository;
     *     private final StorageProperties storage;
     *
     *     // constructor injection
     *
     *     public DocumentDto upload(MultipartFile file) {
     *         // 1. reject empty file
     *         // 2. choose object key (e.g. UUID + original filename)
     *         // 3. s3Client.putObject(...) into storage.bucket()
     *         // 4. build Document entity, set fields, save via documentRepository
     *         // 5. map Document -> DocumentDto and return
     *     }
     *
     *     // private DocumentDto toDto(Document document) { ... }
     * }
     */
}