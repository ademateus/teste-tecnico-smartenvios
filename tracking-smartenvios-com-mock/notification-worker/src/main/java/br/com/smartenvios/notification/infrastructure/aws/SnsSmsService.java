package br.com.smartenvios.notification.infrastructure.aws;

import br.com.smartenvios.notification.application.port.SmsService;
import br.com.smartenvios.notification.config.NotificationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SnsSmsService implements SmsService {
    private static final Logger log = LoggerFactory.getLogger(SnsSmsService.class);
    private final NotificationProperties properties;
    public SnsSmsService(NotificationProperties properties) { this.properties = properties; }

    @Override
    public void send(String trackingCode, String message) {
        log.info("[POC SNS] Enviando SMS para {} trackingCode={} mensagem={}", properties.getDefaultPhone(), trackingCode, message);
    }
}
