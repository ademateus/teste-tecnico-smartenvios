package br.com.smartenvios.tracking.infrastructure.kafka;

import br.com.smartenvios.tracking.avro.TrackingEvent;
import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import br.com.smartenvios.tracking.avro.TrackingMetadata;
import br.com.smartenvios.tracking.config.KafkaTopicProperties;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class KafkaTrackingEventProducerTest {

    @Test
    void shouldSendMessageUsingConfiguredTopicAndTrackingCodeAsKey() {
        KafkaTemplate<String, TrackingEventMessage> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaTopicProperties properties = new KafkaTopicProperties();
        properties.setEvents("tracking-events-test");
        KafkaTrackingEventProducer producer = new KafkaTrackingEventProducer(kafkaTemplate, properties);
        TrackingEventMessage message = message();

        producer.publish(message);

        verify(kafkaTemplate).send("tracking-events-test", "SM82886187440BM", message);
    }

    private TrackingEventMessage message() {
        Instant now = Instant.parse("2025-01-21T14:00:00Z");
        return TrackingEventMessage.newBuilder()
                .setEventId("event-1")
                .setEventType("TRACKING_UPDATED")
                .setTrackingCode("SM82886187440BM")
                .setCarrier("Carriers")
                .setOccurredAt(now)
                .setEvent(TrackingEvent.newBuilder()
                        .setTimestamp(now)
                        .setStatus("Entregue")
                        .setLocation("Rio de Janeiro, RJ")
                        .build())
                .setMetadata(TrackingMetadata.newBuilder()
                        .setSource("carriers-api")
                        .setVersion("1.0")
                        .setProducedAt(now)
                        .setCorrelationId("correlation-1")
                        .build())
                .build();
    }
}
