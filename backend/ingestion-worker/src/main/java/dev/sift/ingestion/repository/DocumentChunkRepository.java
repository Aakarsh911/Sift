package dev.sift.ingestion.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Stores document chunks and their embeddings in the pgvector-backed document_chunks table. */
@Repository
public class DocumentChunkRepository {

    private final JdbcTemplate jdbcTemplate;

    public DocumentChunkRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void replaceChunks(UUID documentId, List<String> contents, List<float[]> embeddings) {
        jdbcTemplate.update("DELETE FROM document_chunks WHERE document_id = ?", documentId);

        List<Object[]> rows = new ArrayList<>(contents.size());
        for (int i = 0; i < contents.size(); i++) {
            rows.add(new Object[] {documentId, i, contents.get(i), toVectorLiteral(embeddings.get(i))});
        }
        jdbcTemplate.batchUpdate(
                "INSERT INTO document_chunks (document_id, chunk_index, content, embedding) VALUES (?, ?, ?, ?::vector)",
                rows);
    }

    private static String toVectorLiteral(float[] embedding) {
        var literal = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) {
                literal.append(',');
            }
            literal.append(embedding[i]);
        }
        return literal.append(']').toString();
    }
}
