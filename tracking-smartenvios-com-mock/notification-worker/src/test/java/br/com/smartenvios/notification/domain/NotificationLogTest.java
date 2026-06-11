package br.com.smartenvios.notification.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationLogTest {

    @Test
    void shouldCreateSuccessLog() {
        NotificationLog log = NotificationLog.success("event-1", "SM82886187440BM", NotificationChannel.SMS);

        assertThat(log.eventId()).isEqualTo("event-1");
        assertThat(log.trackingCode()).isEqualTo("SM82886187440BM");
        assertThat(log.channel()).isEqualTo(NotificationChannel.SMS);
        assertThat(log.status()).isEqualTo("SUCCESS");
        assertThat(log.detail()).isNull();
        assertThat(log.createdAt()).isNotNull();
    }

    @Test
    void shouldCreateErrorLog() {
        NotificationLog log = NotificationLog.error("event-1", "SM82886187440BM", NotificationChannel.EMAIL, "SES timeout");

        assertThat(log.status()).isEqualTo("ERROR");
        assertThat(log.detail()).isEqualTo("SES timeout");
    }
}
