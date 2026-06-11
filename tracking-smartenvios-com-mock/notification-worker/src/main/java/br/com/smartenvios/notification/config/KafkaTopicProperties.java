package br.com.smartenvios.notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "tracking.kafka.topic")
public class KafkaTopicProperties {
    private String events = "tracking-events";
    private String dlq = "tracking-events-dlq";
    public String getEvents() { return events; }
    public void setEvents(String events) { this.events = events; }
    public String getDlq() { return dlq; }
    public void setDlq(String dlq) { this.dlq = dlq; }
}
