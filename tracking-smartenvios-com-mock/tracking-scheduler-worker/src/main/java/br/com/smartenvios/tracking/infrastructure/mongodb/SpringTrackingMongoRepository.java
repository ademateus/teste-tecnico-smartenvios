package br.com.smartenvios.tracking.infrastructure.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringTrackingMongoRepository extends MongoRepository<TrackingMongoDocument, String> {
}
