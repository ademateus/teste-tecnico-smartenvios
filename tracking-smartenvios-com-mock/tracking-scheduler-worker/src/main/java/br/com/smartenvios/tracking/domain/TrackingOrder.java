package br.com.smartenvios.tracking.domain;

import java.util.List;

public record TrackingOrder(String trackingCode, String carrier, List<TrackingEvent> events) {
}
