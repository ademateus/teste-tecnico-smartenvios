package br.com.smartenvios.notification.application.port;

import br.com.smartenvios.tracking.avro.TrackingEventMessage;

public interface DashboardGateway { void updateTrackingStatus(TrackingEventMessage message); }
