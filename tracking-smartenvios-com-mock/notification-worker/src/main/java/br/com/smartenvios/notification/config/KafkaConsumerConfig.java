package br.com.smartenvios.notification.config;

import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfig {
    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<String, TrackingEventMessage> kafkaTemplate,
                                            KafkaRetryProperties retryProperties,
                                            KafkaTopicProperties topicProperties) {
        var recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (record, exception) -> new TopicPartition(topicProperties.getDlq(), record.partition()));
        return new DefaultErrorHandler(recoverer,
                new FixedBackOff(retryProperties.getBackoffMs(), retryProperties.getMaxAttempts()));
    }
}
