package br.com.smartenvios.notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tracking.kafka.retry")
public class KafkaRetryProperties {
    private long maxAttempts = 3;
    private long backoffMs = 3000;

    public long getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(long maxAttempts) { this.maxAttempts = maxAttempts; }
    public long getBackoffMs() { return backoffMs; }
    public void setBackoffMs(long backoffMs) { this.backoffMs = backoffMs; }
}
