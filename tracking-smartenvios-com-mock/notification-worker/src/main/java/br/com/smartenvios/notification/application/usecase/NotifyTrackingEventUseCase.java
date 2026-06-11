package br.com.smartenvios.notification.application.usecase;

import br.com.smartenvios.notification.application.port.*;
import br.com.smartenvios.notification.domain.NotificationChannel;
import br.com.smartenvios.notification.domain.NotificationLog;
import br.com.smartenvios.tracking.avro.TrackingEventMessage;
import org.springframework.stereotype.Service;

@Service
public class NotifyTrackingEventUseCase {
    private final SmsService smsService;
    private final WhatsAppService whatsAppService;
    private final EmailService emailService;
    private final DashboardGateway dashboardGateway;
    private final NotificationLogRepository logRepository;

    public NotifyTrackingEventUseCase(SmsService smsService, WhatsAppService whatsAppService, EmailService emailService,
                                      DashboardGateway dashboardGateway, NotificationLogRepository logRepository) {
        this.smsService = smsService;
        this.whatsAppService = whatsAppService;
        this.emailService = emailService;
        this.dashboardGateway = dashboardGateway;
        this.logRepository = logRepository;
    }

    public void execute(TrackingEventMessage message) {
        String text = buildMessage(message);
        notifySms(message, text);
        notifyWhatsApp(message, text);
        notifyEmail(message, text);
        updateDashboard(message);
    }

    private void notifySms(TrackingEventMessage message, String text) {
        smsService.send(message.getTrackingCode().toString(), text);
        logRepository.save(NotificationLog.success(message.getEventId().toString(), message.getTrackingCode().toString(), NotificationChannel.SMS));
    }

    private void notifyWhatsApp(TrackingEventMessage message, String text) {
        whatsAppService.send(message.getTrackingCode().toString(), text);
        logRepository.save(NotificationLog.success(message.getEventId().toString(), message.getTrackingCode().toString(), NotificationChannel.WHATSAPP));
    }

    private void notifyEmail(TrackingEventMessage message, String text) {
        emailService.send(message.getTrackingCode().toString(), "Atualização do pedido " + message.getTrackingCode(), text);
        logRepository.save(NotificationLog.success(message.getEventId().toString(), message.getTrackingCode().toString(), NotificationChannel.EMAIL));
    }

    private void updateDashboard(TrackingEventMessage message) {
        dashboardGateway.updateTrackingStatus(message);
        logRepository.save(NotificationLog.success(message.getEventId().toString(), message.getTrackingCode().toString(), NotificationChannel.DASHBOARD));
    }

    private String buildMessage(TrackingEventMessage message) {
        return "Atualização do pedido " + message.getTrackingCode()
                + ": " + message.getEvent().getStatus()
                + " em " + message.getEvent().getLocation();
    }
}
