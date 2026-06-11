package br.com.smartenvios.tracking.infrastructure.api;

import br.com.smartenvios.tracking.application.port.TrackingApiGateway;
import br.com.smartenvios.tracking.config.CarriersApiProperties;
import br.com.smartenvios.tracking.domain.TrackingEvent;
import br.com.smartenvios.tracking.domain.TrackingOrder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.List;

@Component
public class CarriersTrackingApiClient implements TrackingApiGateway {
    private final WebClient webClient;

    public CarriersTrackingApiClient(CarriersApiProperties properties, WebClient.Builder builder) {
        this.webClient = builder.baseUrl(properties.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + properties.getBearerToken())
                .build();
    }

    @Override
    public TrackingOrder findByTrackingCode(String trackingCode) {
        CarriersTrackingResponse response = webClient.get()
                .uri("/client/Carriers/Tracking/{trackingCode}", trackingCode)
                .retrieve()
                .bodyToMono(CarriersTrackingResponse.class)
                .block();
        if (response == null) throw new IllegalStateException("Tracking não encontrado: " + trackingCode);
        return response.toDomain();
    }

    public record CarriersTrackingResponse(String trackingCode, String carrier, List<CarriersEventResponse> events) {
        TrackingOrder toDomain() {
            return new TrackingOrder(trackingCode, carrier, events.stream().map(CarriersEventResponse::toDomain).toList());
        }
    }
    public record CarriersEventResponse(Instant timestamp, String status, String location) {
        TrackingEvent toDomain() { return new TrackingEvent(timestamp, status, location); }
    }
}
