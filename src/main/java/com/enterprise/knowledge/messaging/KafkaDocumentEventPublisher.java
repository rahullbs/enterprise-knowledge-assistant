package com.enterprise.knowledge.messaging;

import com.enterprise.knowledge.config.ApplicationProperties;
import com.enterprise.knowledge.exception.KafkaPublishException;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaDocumentEventPublisher {

    private static final long SEND_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ApplicationProperties.Messaging properties;

    public KafkaDocumentEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                                       ApplicationProperties applicationProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.properties = applicationProperties.messaging();
    }

    public void publishDocumentUploaded(UUID documentId) {
        send(properties.documentUploadedTopic(), documentId,
                new DocumentUploadedEvent(documentId, Instant.now()));
    }

    public void publishDocumentTextExtracted(UUID documentId, UUID documentTextId) {
        send(properties.documentTextExtractedTopic(), documentId,
                new DocumentTextExtractedEvent(documentId, documentTextId, Instant.now()));
    }

    private void send(String topic, UUID key, Object event) {
        try {
            kafkaTemplate.send(topic, key.toString(), event).get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new KafkaPublishException("Kafka event publishing was interrupted.", exception);
        } catch (Exception exception) {
            throw new KafkaPublishException("Unable to publish the document processing event.", exception);
        }
    }
}
