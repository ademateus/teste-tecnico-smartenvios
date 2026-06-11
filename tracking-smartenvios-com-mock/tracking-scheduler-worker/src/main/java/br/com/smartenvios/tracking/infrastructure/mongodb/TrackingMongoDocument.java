package br.com.smartenvios.tracking.infrastructure.mongodb;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document(collection = "tracking_orders")
public class TrackingMongoDocument {
    @Id
    private String trackingCode;
    private String carrier;
    private List<TrackingEventDocument> events;

    public String getTrackingCode() { return trackingCode; }
    public void setTrackingCode(String trackingCode) { this.trackingCode = trackingCode; }
    public String getCarrier() { return carrier; }
    public void setCarrier(String carrier) { this.carrier = carrier; }
    public List<TrackingEventDocument> getEvents() { return events; }
    public void setEvents(List<TrackingEventDocument> events) { this.events = events; }
}
