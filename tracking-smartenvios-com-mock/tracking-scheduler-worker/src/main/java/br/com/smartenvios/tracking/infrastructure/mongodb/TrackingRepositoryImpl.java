package br.com.smartenvios.tracking.infrastructure.mongodb;

import br.com.smartenvios.tracking.application.port.TrackingRepository;
import br.com.smartenvios.tracking.domain.TrackingEvent;
import br.com.smartenvios.tracking.domain.TrackingOrder;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class TrackingRepositoryImpl implements TrackingRepository {
    private final SpringTrackingMongoRepository repository;

    public TrackingRepositoryImpl(SpringTrackingMongoRepository repository) { this.repository = repository; }

    @Override
    public Optional<TrackingOrder> findByTrackingCode(String trackingCode) {
        return repository.findById(trackingCode).map(this::toDomain);
    }

    @Override
    public void save(TrackingOrder trackingOrder) { repository.save(toDocument(trackingOrder)); }

    private TrackingOrder toDomain(TrackingMongoDocument doc) {
        return new TrackingOrder(doc.getTrackingCode(), doc.getCarrier(),
                doc.getEvents().stream().map(e -> new TrackingEvent(e.getTimestamp(), e.getStatus(), e.getLocation())).toList());
    }

    private TrackingMongoDocument toDocument(TrackingOrder order) {
        TrackingMongoDocument doc = new TrackingMongoDocument();
        doc.setTrackingCode(order.trackingCode());
        doc.setCarrier(order.carrier());
        doc.setEvents(order.events().stream().map(e -> {
            TrackingEventDocument d = new TrackingEventDocument();
            d.setTimestamp(e.timestamp());
            d.setStatus(e.status());
            d.setLocation(e.location());
            return d;
        }).toList());
        return doc;
    }
}
