package br.com.smartenvios.tracking.application.port;

import br.com.smartenvios.tracking.domain.TrackingOrder;

public interface TrackingApiGateway {
    TrackingOrder findByTrackingCode(String trackingCode);
}
