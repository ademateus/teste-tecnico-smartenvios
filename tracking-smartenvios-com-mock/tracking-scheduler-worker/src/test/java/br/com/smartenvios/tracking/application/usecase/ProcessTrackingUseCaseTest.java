package br.com.smartenvios.tracking.application.usecase;

import br.com.smartenvios.tracking.application.port.TrackingApiGateway;
import br.com.smartenvios.tracking.application.port.TrackingEventProducer;
import br.com.smartenvios.tracking.application.port.TrackingRepository;
import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import br.com.smartenvios.tracking.domain.TrackingEvent;
import br.com.smartenvios.tracking.domain.TrackingOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessTrackingUseCaseTest {

    @Mock
    private TrackingApiGateway trackingApiGateway;

    @Mock
    private TrackingRepository trackingRepository;

    @Mock
    private TrackingEventProducer trackingEventProducer;

    private ProcessTrackingUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ProcessTrackingUseCase(trackingApiGateway, trackingRepository, trackingEventProducer);
    }

    @Test
    void shouldSaveNewTrackingOrderAndPublishAllEventsWhenDocumentDoesNotExist() {
        TrackingEvent event1 = event("2025-01-20T10:30:00Z", "Em trânsito", "São Paulo, SP");
        TrackingEvent event2 = event("2025-01-21T14:00:00Z", "Entregue", "Rio de Janeiro, RJ");
        TrackingOrder apiOrder = new TrackingOrder("SM82886187440BM", "Carriers", List.of(event1, event2));

        when(trackingApiGateway.findByTrackingCode("SM82886187440BM")).thenReturn(apiOrder);
        when(trackingRepository.findByTrackingCode("SM82886187440BM")).thenReturn(Optional.empty());

        useCase.execute("SM82886187440BM");

        verify(trackingRepository).save(apiOrder);

        ArgumentCaptor<TrackingEventMessage> captor = ArgumentCaptor.forClass(TrackingEventMessage.class);
        verify(trackingEventProducer, times(2)).publish(captor.capture());

        assertThat(captor.getAllValues())
                .extracting(message -> message.getTrackingCode().toString())
                .containsExactly("SM82886187440BM", "SM82886187440BM");

        assertThat(captor.getAllValues())
                .extracting(message -> message.getEvent().getStatus().toString())
                .containsExactly("Em trânsito", "Entregue");
    }

    @Test
    void shouldSaveOrderAndPublishOnlyNewEventsWhenDocumentAlreadyExists() {
        TrackingEvent existingEvent = event("2025-01-20T10:30:00Z", "Em trânsito", "São Paulo, SP");
        TrackingEvent newEvent = event("2025-01-21T14:00:00Z", "Entregue", "Rio de Janeiro, RJ");

        TrackingOrder currentOrder = new TrackingOrder("SM82886187440BM", "Carriers", List.of(existingEvent));
        TrackingOrder apiOrder = new TrackingOrder("SM82886187440BM", "Carriers", List.of(existingEvent, newEvent));

        when(trackingApiGateway.findByTrackingCode("SM82886187440BM")).thenReturn(apiOrder);
        when(trackingRepository.findByTrackingCode("SM82886187440BM")).thenReturn(Optional.of(currentOrder));

        useCase.execute("SM82886187440BM");

        verify(trackingRepository).save(apiOrder);

        ArgumentCaptor<TrackingEventMessage> captor = ArgumentCaptor.forClass(TrackingEventMessage.class);
        verify(trackingEventProducer).publish(captor.capture());

        assertThat(captor.getValue().getTrackingCode().toString()).isEqualTo("SM82886187440BM");
        assertThat(captor.getValue().getCarrier().toString()).isEqualTo("Carriers");
        assertThat(captor.getValue().getEvent().getStatus().toString()).isEqualTo("Entregue");
        assertThat(captor.getValue().getMetadata().getSource().toString()).isEqualTo("carriers-api");
    }

    @Test
    void shouldDoNothingWhenThereAreNoNewEvents() {
        TrackingEvent event = event("2025-01-20T10:30:00Z", "Em trânsito", "São Paulo, SP");
        TrackingOrder currentOrder = new TrackingOrder("SM82886187440BM", "Carriers", List.of(event));
        TrackingOrder apiOrder = new TrackingOrder("SM82886187440BM", "Carriers", List.of(event));

        when(trackingApiGateway.findByTrackingCode("SM82886187440BM")).thenReturn(apiOrder);
        when(trackingRepository.findByTrackingCode("SM82886187440BM")).thenReturn(Optional.of(currentOrder));

        useCase.execute("SM82886187440BM");

        verify(trackingRepository, never()).save(any());
        verify(trackingEventProducer, never()).publish(any());
    }

    private TrackingEvent event(String timestamp, String status, String location) {
        return new TrackingEvent(Instant.parse(timestamp), status, location);
    }
}
