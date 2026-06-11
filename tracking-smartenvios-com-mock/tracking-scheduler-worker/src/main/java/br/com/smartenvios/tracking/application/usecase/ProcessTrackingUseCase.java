package br.com.smartenvios.tracking.application.usecase;

import br.com.smartenvios.tracking.application.port.TrackingApiGateway;
import br.com.smartenvios.tracking.application.port.TrackingEventProducer;
import br.com.smartenvios.tracking.application.port.TrackingRepository;
import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import br.com.smartenvios.tracking.avro.TrackingMetadata;
import br.com.smartenvios.tracking.domain.TrackingEvent;
import br.com.smartenvios.tracking.domain.TrackingOrder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProcessTrackingUseCase {
    private final TrackingApiGateway trackingApiGateway;
    private final TrackingRepository trackingRepository;
    private final TrackingEventProducer trackingEventProducer;

    public ProcessTrackingUseCase(TrackingApiGateway trackingApiGateway,
                                  TrackingRepository trackingRepository,
                                  TrackingEventProducer trackingEventProducer) {
        this.trackingApiGateway = trackingApiGateway;
        this.trackingRepository = trackingRepository;
        this.trackingEventProducer = trackingEventProducer;
    }

    public void execute(String trackingCode) {
        TrackingOrder apiOrder = trackingApiGateway.findByTrackingCode(trackingCode);
        Optional<TrackingOrder> currentOrder = trackingRepository.findByTrackingCode(trackingCode);
        List<TrackingEvent> newEvents = identifyNewEvents(apiOrder, currentOrder);
        if (newEvents.isEmpty()) return;
        trackingRepository.save(apiOrder);
        newEvents.forEach(event -> trackingEventProducer.publish(toAvro(apiOrder, event)));
    }

    private List<TrackingEvent> identifyNewEvents(TrackingOrder apiOrder, Optional<TrackingOrder> currentOrder) {
        if (currentOrder.isEmpty()) return apiOrder.events();
        Set<String> currentKeys = currentOrder.get().events().stream().map(TrackingEvent::businessKey).collect(Collectors.toSet());
        return apiOrder.events().stream().filter(event -> !currentKeys.contains(event.businessKey())).toList();
    }

    private TrackingEventMessage toAvro(TrackingOrder order, TrackingEvent event) {
        Instant now = Instant.now();
        return TrackingEventMessage.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("TRACKING_UPDATED")
                .setTrackingCode(order.trackingCode())
                .setCarrier(order.carrier())
                .setOccurredAt(event.timestamp())
                .setEvent(br.com.smartenvios.tracking.avro.TrackingEvent.newBuilder()
                        .setTimestamp(event.timestamp())
                        .setStatus(event.status())
                        .setLocation(event.location())
                        .build())
                .setMetadata(TrackingMetadata.newBuilder()
                        .setSource("carriers-api")
                        .setVersion("1.0")
                        .setProducedAt(now)
                        .setCorrelationId(UUID.randomUUID().toString())
                        .build())
                .build();
    }
}
