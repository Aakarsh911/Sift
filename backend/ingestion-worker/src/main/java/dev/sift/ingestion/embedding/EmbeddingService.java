package dev.sift.ingestion.embedding;

import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

/** Turns chunks of text into embedding vectors using the configured embedding model. */
@Service
public class EmbeddingService {

    private static final int BATCH_SIZE = 100;

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public List<float[]> embed(List<String> chunks) {
        List<float[]> embeddings = new ArrayList<>(chunks.size());
        for (int start = 0; start < chunks.size(); start += BATCH_SIZE) {
            int end = Math.min(start + BATCH_SIZE, chunks.size());
            embeddings.addAll(embeddingModel.embed(chunks.subList(start, end)));
        }
        return embeddings;
    }
}
