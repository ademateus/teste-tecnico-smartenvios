package br.com.smartenvios.notification.config;

import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class KafkaConsumerConfigTest {

    @Test
    void shouldCreateDefaultErrorHandlerUsingRetryAndDlqProperties() {
        KafkaTemplate<String, TrackingEventMessage> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaRetryProperties retryProperties = new KafkaRetryProperties();
        retryProperties.setMaxAttempts(5);
        retryProperties.setBackoffMs(1000);

        KafkaTopicProperties topicProperties = new KafkaTopicProperties();
        topicProperties.setDlq("tracking-events-dlq-test");

        KafkaConsumerConfig config = new KafkaConsumerConfig();

        DefaultErrorHandler errorHandler = config.errorHandler(kafkaTemplate, retryProperties, topicProperties);

        assertThat(errorHandler).isNotNull();
    }
}
