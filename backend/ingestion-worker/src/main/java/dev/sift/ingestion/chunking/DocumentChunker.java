package dev.sift.ingestion.chunking;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Splits extracted document text into overlapping chunks for embedding. */
@Component
public class DocumentChunker {

    private static final int CHUNK_SIZE = 1000;
    private static final int OVERLAP = 200;

    public List<String> chunk(String text) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return chunks;
        }

        int step = CHUNK_SIZE - OVERLAP;
        for (int start = 0; start < text.length(); start += step) {
            int end = Math.min(start + CHUNK_SIZE, text.length());
            String piece = text.substring(start, end).strip();
            if (!piece.isEmpty()) {
                chunks.add(piece);
            }
            if (end == text.length()) {
                break;
            }
        }
        return chunks;
    }
}
