package br.com.smartenvios.notification.infrastructure.kafka;

import br.com.smartenvios.notification.application.usecase.NotifyTrackingEventUseCase;
import br.com.smartenvios.tracking.avro.TrackingEvent;
import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import br.com.smartenvios.tracking.avro.TrackingMetadata;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class TrackingEventConsumerTest {

    @Test
    void shouldDelegateMessageToUseCase() {
        NotifyTrackingEventUseCase useCase = mock(NotifyTrackingEventUseCase.class);
        TrackingEventConsumer consumer = new TrackingEventConsumer(useCase);
        TrackingEventMessage message = message();

        consumer.consume(message);

        verify(useCase).execute(message);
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
