package br.com.smartenvios.tracking.infrastructure.kafka;

import br.com.smartenvios.tracking.application.port.TrackingEventProducer;
import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import br.com.smartenvios.tracking.config.KafkaTopicProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaTrackingEventProducer implements TrackingEventProducer {
    private final KafkaTemplate<String, TrackingEventMessage> kafkaTemplate;
    private final KafkaTopicProperties topicProperties;

    public KafkaTrackingEventProducer(KafkaTemplate<String, TrackingEventMessage> kafkaTemplate,
                                      KafkaTopicProperties topicProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicProperties = topicProperties;
    }

    @Override
    public void publish(TrackingEventMessage message) {
        kafkaTemplate.send(topicProperties.getEvents(), message.getTrackingCode().toString(), message);
    }
}
