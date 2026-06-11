package br.com.smartenvios.notification.infrastructure.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringNotificationLogMongoRepository extends MongoRepository<NotificationLogDocument, String> {
}
