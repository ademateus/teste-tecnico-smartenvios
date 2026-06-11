package br.com.smartenvios.notification.infrastructure.mongodb;

import br.com.smartenvios.notification.application.port.NotificationLogRepository;
import br.com.smartenvios.notification.domain.NotificationLog;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public class NotificationLogRepositoryImpl implements NotificationLogRepository {
    private final SpringNotificationLogMongoRepository repository;
    public NotificationLogRepositoryImpl(SpringNotificationLogMongoRepository repository) { this.repository = repository; }

    @Override
    public void save(NotificationLog log) {
        NotificationLogDocument doc = new NotificationLogDocument();
        doc.setId(UUID.randomUUID().toString());
        doc.setEventId(log.eventId());
        doc.setTrackingCode(log.trackingCode());
        doc.setChannel(log.channel().name());
        doc.setStatus(log.status());
        doc.setDetail(log.detail());
        doc.setCreatedAt(log.createdAt());
        repository.save(doc);
    }
}
