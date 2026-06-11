package br.com.smartenvios.notification.application.usecase;

import br.com.smartenvios.notification.application.port.*;
import br.com.smartenvios.notification.domain.NotificationChannel;
import br.com.smartenvios.notification.domain.NotificationLog;
import br.com.smartenvios.tracking.avro.TrackingEvent;
import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import br.com.smartenvios.tracking.avro.TrackingMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotifyTrackingEventUseCaseTest {

    @Mock
    private SmsService smsService;

    @Mock
    private WhatsAppService whatsAppService;

    @Mock
    private EmailService emailService;

    @Mock
    private DashboardGateway dashboardGateway;

    @Mock
    private NotificationLogRepository logRepository;

    private NotifyTrackingEventUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new NotifyTrackingEventUseCase(
                smsService,
                whatsAppService,
                emailService,
                dashboardGateway,
                logRepository
        );
    }

    @Test
    void shouldSendAllNotificationsUpdateDashboardAndSaveLogs() {
        TrackingEventMessage message = message();
        String expectedText = "Atualização do pedido SM82886187440BM: Entregue em Rio de Janeiro, RJ";

        useCase.execute(message);

        verify(smsService).send("SM82886187440BM", expectedText);
        verify(whatsAppService).send("SM82886187440BM", expectedText);
        verify(emailService).send("SM82886187440BM", "Atualização do pedido SM82886187440BM", expectedText);
        verify(dashboardGateway).updateTrackingStatus(message);

        ArgumentCaptor<NotificationLog> captor = ArgumentCaptor.forClass(NotificationLog.class);
        verify(logRepository, times(4)).save(captor.capture());

        assertThat(captor.getAllValues())
                .extracting(NotificationLog::channel)
                .containsExactly(
                        NotificationChannel.SMS,
                        NotificationChannel.WHATSAPP,
                        NotificationChannel.EMAIL,
                        NotificationChannel.DASHBOARD
                );

        assertThat(captor.getAllValues())
                .extracting(NotificationLog::status)
                .containsOnly("SUCCESS");
    }

    @Test
    void shouldPropagateExceptionAndStopProcessingWhenSmsFails() {
        TrackingEventMessage message = message();
        doThrow(new RuntimeException("SNS unavailable"))
                .when(smsService)
                .send(anyString(), anyString());

        assertThatThrownBy(() -> useCase.execute(message))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("SNS unavailable");

        verifyNoInteractions(whatsAppService, emailService, dashboardGateway, logRepository);
    }

    private TrackingEventMessage message() {
        Instant now = Instant.parse("2025-01-21T14:00:00Z");
        return TrackingEventMessage.newBuilder()
                .setEventId("event-1")
                .setEventType("TRACKING_UPDATED")
                .setTrackingCode("SM82886187440BM")
                .setCarrier("Carriers")
                .setOccurredAt(now)
                .setEvent(TrackingEvent.newBuilder()
                        .setTimestamp(now)
                        .setStatus("Entregue")
                        .setLocation("Rio de Janeiro, RJ")
                        .build())
                .setMetadata(TrackingMetadata.newBuilder()
                        .setSource("carriers-api")
                        .setVersion("1.0")
                        .setProducedAt(now)
                        .setCorrelationId("correlation-1")
                        .build())
                .build();
    }
}
