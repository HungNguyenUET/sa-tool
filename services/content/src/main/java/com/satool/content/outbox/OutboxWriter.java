package com.satool.content.outbox;

import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** Writes an event in the caller's transaction (ADR-0006). Never talks to Kafka directly. */
@Component
public class OutboxWriter {

    private final OutboxRepository repository;
    private final JsonMapper jsonMapper;

    OutboxWriter(OutboxRepository repository, JsonMapper jsonMapper) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void append(UUID eventId, String aggregateType, UUID aggregateId, Object event, Instant now) {
        String payload = jsonMapper.writeValueAsString(event);
        repository.save(new OutboxEvent(eventId, aggregateType, aggregateId, event.getClass().getSimpleName(), payload, now));
    }
}
