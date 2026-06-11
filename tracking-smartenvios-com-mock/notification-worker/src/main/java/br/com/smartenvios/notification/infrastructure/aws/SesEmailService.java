package br.com.smartenvios.notification.infrastructure.aws;

import br.com.smartenvios.notification.application.port.EmailService;
import br.com.smartenvios.notification.config.NotificationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SesEmailService implements EmailService {
    private static final Logger log = LoggerFactory.getLogger(SesEmailService.class);
    private final NotificationProperties properties;
    public SesEmailService(NotificationProperties properties) { this.properties = properties; }

    @Override
    public void send(String trackingCode, String subject, String message) {
        log.info("[POC SES] Enviando email para {} trackingCode={} assunto={} mensagem={}", properties.getDefaultEmail(), trackingCode, subject, message);
    }
}
