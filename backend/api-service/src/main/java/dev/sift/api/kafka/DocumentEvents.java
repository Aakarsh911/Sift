package dev.sift.api.kafka;

import dev.sift.common.event.DocumentIngestedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DocumentEvents {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String documentIngestedTopic;

    public DocumentEvents(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${sift.kafka.document-ingested-topic:document.ingested}") String documentIngestedTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.documentIngestedTopic = documentIngestedTopic;
    }

    public void publishIngested(DocumentIngestedEvent event) {
        kafkaTemplate.send(documentIngestedTopic, event.documentId().toString(), event);
    }
}
