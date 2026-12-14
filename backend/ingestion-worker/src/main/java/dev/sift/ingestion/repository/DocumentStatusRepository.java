package dev.sift.ingestion.repository;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Updates the ingestion status of rows in the documents table owned by api-service. */
@Repository
public class DocumentStatusRepository {

    private final JdbcTemplate jdbcTemplate;

    public DocumentStatusRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void updateStatus(UUID documentId, String status) {
        jdbcTemplate.update("UPDATE documents SET status = ?, updated_at = now() WHERE id = ?", status, documentId);
    }
}
