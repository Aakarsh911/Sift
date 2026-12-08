package dev.sift.common.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentDto(
        UUID id,
        String filename,
        String contentType,
        long size,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {}
