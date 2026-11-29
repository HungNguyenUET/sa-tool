package com.satool.discovery.post;

import com.satool.discovery.events.ContentPostEvents;
import com.satool.discovery.events.ContentPostEvents.PostTranslationPublished;
import com.satool.discovery.events.ContentPostEvents.PostTranslationUnpublished;
import java.nio.charset.StandardCharsets;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/** Keeps post_view in sync with content-service. Failures are retried, then sent to the .dlt topic. */
@Component
class ContentEventsListener {

    private static final Logger log = LoggerFactory.getLogger(ContentEventsListener.class);

    private final PostViewRepository repository;
    private final JsonMapper tolerantReader;

    ContentEventsListener(PostViewRepository repository, JsonMapper jsonMapper) {
        this.repository = repository;
        this.tolerantReader = jsonMapper.rebuild()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
    }

    @KafkaListener(topics = ContentPostEvents.TOPIC)
    @Transactional
    void on(ConsumerRecord<String, String> record) {
        Header typeHeader = record.headers().lastHeader("eventType");
        String type = typeHeader == null ? "" : new String(typeHeader.value(), StandardCharsets.UTF_8);
        switch (type) {
            case "PostTranslationPublished" -> {
                var event = tolerantReader.readValue(record.value(), PostTranslationPublished.class);
                if (repository.markProcessed(event.eventId())) {
                    repository.upsert(event);
                }
            }
            case "PostTranslationUnpublished" -> {
                var event = tolerantReader.readValue(record.value(), PostTranslationUnpublished.class);
                if (repository.markProcessed(event.eventId())) {
                    repository.delete(event.postId(), event.locale());
                }
            }
            default -> log.debug("Ignoring event type '{}' at offset {}", type, record.offset());
        }
    }
}
