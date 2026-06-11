package br.com.smartenvios.tracking.application.port;

import br.com.smartenvios.tracking.domain.TrackingOrder;
import java.util.Optional;

public interface TrackingRepository {
    Optional<TrackingOrder> findByTrackingCode(String trackingCode);
    void save(TrackingOrder trackingOrder);
}
