package br.com.smartenvios.tracking.infrastructure.mongodb;

import java.time.Instant;

public class TrackingEventDocument {
    private Instant timestamp;
    private String status;
    private String location;

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
