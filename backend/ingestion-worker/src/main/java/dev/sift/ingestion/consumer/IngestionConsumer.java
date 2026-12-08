package dev.sift.ingestion.consumer;

import dev.sift.common.event.DocumentIngestedEvent;
import dev.sift.ingestion.service.IngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Consumes document-ingested events and hands each document to ingestion. */
@Component
public class IngestionConsumer {

    private static final Logger log = LoggerFactory.getLogger(IngestionConsumer.class);

    private final IngestionService ingestionService;

    public IngestionConsumer(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @KafkaListener(
            topics = "${sift.kafka.document-ingested-topic:document.ingested}",
            groupId = "${spring.application.name}")
    public void onDocumentIngested(DocumentIngestedEvent event) {
        log.info("Received document ingested event: {}", event);
        ingestionService.ingest(event);
    }
}
