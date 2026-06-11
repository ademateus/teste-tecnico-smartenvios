package br.com.smartenvios.notification.infrastructure.kafka;

import br.com.smartenvios.notification.application.usecase.NotifyTrackingEventUseCase;
import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TrackingEventConsumer {
    private final NotifyTrackingEventUseCase useCase;

    public TrackingEventConsumer(NotifyTrackingEventUseCase useCase) { this.useCase = useCase; }

    @KafkaListener(topics = "${tracking.kafka.topic.events}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(TrackingEventMessage message) {
        useCase.execute(message);
    }
}
