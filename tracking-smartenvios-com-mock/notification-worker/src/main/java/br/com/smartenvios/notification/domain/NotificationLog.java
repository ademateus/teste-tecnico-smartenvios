package br.com.smartenvios.notification.domain;

import java.time.Instant;

public record NotificationLog(String eventId, String trackingCode, NotificationChannel channel, String status, String detail, Instant createdAt) {
    public static NotificationLog success(String eventId, String trackingCode, NotificationChannel channel) {
        return new NotificationLog(eventId, trackingCode, channel, "SUCCESS", null, Instant.now());
    }
    public static NotificationLog error(String eventId, String trackingCode, NotificationChannel channel, String detail) {
        return new NotificationLog(eventId, trackingCode, channel, "ERROR", detail, Instant.now());
    }
}
