package com.satool.content.outbox;

import com.satool.content.events.PostEvents;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Polls the outbox and publishes to Kafka. At-least-once: a crash between send and commit
 * re-sends the row, so consumers dedupe on eventId.
 */
@Component
class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private static final int BATCH_SIZE = 100;

    private final OutboxRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final Clock clock;

    OutboxRelay(OutboxRepository repository, KafkaTemplate<String, String> kafkaTemplate, Clock clock) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${satool.outbox.poll-interval:500ms}")
    @Transactional
    public void relay() {
        List<OutboxEvent> batch = repository.lockNextBatch(BATCH_SIZE);
        for (OutboxEvent event : batch) {
            var record = new ProducerRecord<>(PostEvents.TOPIC, event.getAggregateId().toString(), event.getPayload());
            record.headers().add("eventType", event.getEventType().getBytes(StandardCharsets.UTF_8));
            record.headers().add("eventId", event.getId().toString().getBytes(StandardCharsets.UTF_8));
            try {
                kafkaTemplate.send(record).get(10, TimeUnit.SECONDS);
            } catch (Exception e) {
                // Stop the batch to keep per-post ordering; rows stay unpublished and are retried next poll.
                log.warn("Outbox relay failed for event {}, will retry", event.getId(), e);
                return;
            }
            event.markPublished(clock.instant());
        }
    }
}
