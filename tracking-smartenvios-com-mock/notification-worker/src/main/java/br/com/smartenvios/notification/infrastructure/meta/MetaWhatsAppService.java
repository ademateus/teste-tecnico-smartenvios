package br.com.smartenvios.notification.infrastructure.meta;

import br.com.smartenvios.notification.application.port.WhatsAppService;
import br.com.smartenvios.notification.config.NotificationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MetaWhatsAppService implements WhatsAppService {
    private static final Logger log = LoggerFactory.getLogger(MetaWhatsAppService.class);
    private final NotificationProperties properties;
    public MetaWhatsAppService(NotificationProperties properties) { this.properties = properties; }

    @Override
    public void send(String trackingCode, String message) {
        log.info("[POC META] Enviando WhatsApp para {} trackingCode={} mensagem={}", properties.getDefaultPhone(), trackingCode, message);
    }
}
