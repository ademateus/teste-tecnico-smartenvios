package br.com.smartenvios.tracking.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class TrackingEventTest {

    @Test
    void shouldBuildBusinessKeyUsingTimestampStatusAndLocation() {
        TrackingEvent event = new TrackingEvent(
                Instant.parse("2025-01-21T14:00:00Z"),
                "Entregue",
                "Rio de Janeiro, RJ"
        );

        assertThat(event.businessKey())
                .isEqualTo("2025-01-21T14:00:00Z|Entregue|Rio de Janeiro, RJ");
    }
}
