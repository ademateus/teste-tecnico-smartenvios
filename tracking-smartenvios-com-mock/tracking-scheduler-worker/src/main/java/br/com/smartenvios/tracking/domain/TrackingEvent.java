package br.com.smartenvios.tracking.domain;

import java.time.Instant;

public record TrackingEvent(Instant timestamp, String status, String location) {
    public String businessKey() {
        return timestamp + "|" + status + "|" + location;
    }
}
