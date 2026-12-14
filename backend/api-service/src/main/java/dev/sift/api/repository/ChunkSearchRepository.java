package dev.sift.api.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Finds the document chunks whose embeddings are closest to a query embedding. */
@Repository
public class ChunkSearchRepository {

    private static final String SEARCH_SQL = """
            SELECT c.document_id, d.filename, c.chunk_index, c.content,
                   1 - (c.embedding <=> ?::vector) AS similarity
            FROM document_chunks c
            JOIN documents d ON d.id = c.document_id
            WHERE d.status = 'READY'
            ORDER BY c.embedding <=> ?::vector
            LIMIT ?
            """;

    private final JdbcTemplate jdbcTemplate;

    public ChunkSearchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<RetrievedChunk> findClosest(float[] embedding, int limit) {
        String vector = toVectorLiteral(embedding);
        return jdbcTemplate.query(
                SEARCH_SQL,
                (rs, rowNum) -> new RetrievedChunk(
                        rs.getObject("document_id", UUID.class),
                        rs.getString("filename"),
                        rs.getInt("chunk_index"),
                        rs.getString("content"),
                        rs.getDouble("similarity")),
                vector,
                vector,
                limit);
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

    public record RetrievedChunk(UUID documentId, String filename, int chunkIndex, String content, double similarity) {}
}
