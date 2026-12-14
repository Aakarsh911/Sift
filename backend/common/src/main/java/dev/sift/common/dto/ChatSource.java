package dev.sift.common.dto;

import java.util.UUID;

/** A chunk that was given to the model as context, with its cosine similarity to the question (1 = identical). */
public record ChatSource(UUID documentId, String filename, int chunkIndex, double similarity) {}
