package dev.sift.common.event;

import java.util.UUID;

/** Payload published when a document has been stored and is ready to ingest. */
public record DocumentIngestedEvent(
        UUID documentId, String bucketName, String objectKey, String filename, String contentType) {}
