package br.com.smartenvios.notification.infrastructure.dashboard;

import br.com.smartenvios.notification.application.port.DashboardGateway;
import br.com.smartenvios.notification.config.NotificationProperties;
import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class DashboardApiClient implements DashboardGateway {
    private static final Logger log = LoggerFactory.getLogger(DashboardApiClient.class);
    private final WebClient webClient;
    private final NotificationProperties properties;

    public DashboardApiClient(WebClient.Builder builder, NotificationProperties properties) {
        this.webClient = builder.build();
        this.properties = properties;
    }

    @Override
    public void updateTrackingStatus(TrackingEventMessage message) {
        DashboardUpdateRequest request = new DashboardUpdateRequest(
                message.getTrackingCode().toString(),
                message.getCarrier().toString(),
                message.getEvent().getStatus().toString(),
                message.getEvent().getLocation().toString(),
                message.getEvent().getTimestamp().toString()
        );
        try {
            webClient.post()
                    .uri(properties.getDashboardUrl())
                    .bodyValue(request)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (Exception ex) {
            log.warn("[POC DASHBOARD] API indisponível. Simulando atualização. trackingCode={}", message.getTrackingCode());
        }
    }

    public record DashboardUpdateRequest(String trackingCode, String carrier, String status, String location, String timestamp) {}
}
