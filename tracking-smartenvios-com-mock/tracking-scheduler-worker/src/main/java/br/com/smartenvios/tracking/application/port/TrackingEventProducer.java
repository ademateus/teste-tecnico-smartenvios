package br.com.smartenvios.tracking.application.port;

import br.com.smartenvios.tracking.avro.TrackingEventMessage;

public interface TrackingEventProducer {
    void publish(TrackingEventMessage message);
}
