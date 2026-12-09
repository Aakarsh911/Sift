package dev.sift.ingestion.extraction;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Component;

/** Turns raw document bytes (PDF, Word, plain text, ...) into plain text using Apache Tika. */
@Component
public class TextExtractor {

    private final Tika tika;

    public TextExtractor() {
        this.tika = new Tika();
        // Tika truncates to 100k characters by default; -1 removes the limit.
        this.tika.setMaxStringLength(-1);
    }

    public String extract(byte[] content) {
        try (var input = new ByteArrayInputStream(content)) {
            return tika.parseToString(input);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read document", e);
        } catch (TikaException e) {
            throw new IllegalStateException("Failed to extract text", e);
        }
    }
}
