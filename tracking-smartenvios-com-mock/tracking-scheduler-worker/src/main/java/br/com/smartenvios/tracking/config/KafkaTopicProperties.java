package br.com.smartenvios.tracking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "tracking.kafka.topic")
public class KafkaTopicProperties {
    private String events = "tracking-events";

    public String getEvents() { return events; }
    public void setEvents(String events) { this.events = events; }
}
