package com.satool.discovery.events;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Consumer-side view of content-service events (tolerant reader: only the fields discovery needs,
 * unknown fields are ignored). Wire contract: contracts/events/content.post.events.v1.schema.json.
 */
public final class ContentPostEvents {

    public static final String TOPIC = "content.post.events.v1";

    private ContentPostEvents() {
    }

    public record PostTranslationPublished(
            UUID eventId,
            UUID workspaceId,
            UUID postId,
            String locale,
            String slug,
            String title,
            String summary,
            String bodyMarkdown,
            List<String> tags,
            UUID seriesId,
            Integer seriesOrder,
            Instant publishedAt) {
    }

    public record PostTranslationUnpublished(
            UUID eventId,
            UUID postId,
            String locale) {
    }
}
