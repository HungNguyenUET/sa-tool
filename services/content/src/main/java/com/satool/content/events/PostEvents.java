package com.satool.content.events;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Events published by content-service (producer side).
 * Wire contract: contracts/events/content.post.events.v1.schema.json. Changes must stay backward compatible.
 */
public final class PostEvents {

    public static final String TOPIC = "content.post.events.v1";

    private PostEvents() {
    }

    /** One translation of a post was published. Partition key = postId. */
    public record PostTranslationPublished(
            UUID eventId,
            Instant occurredAt,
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

    /** One translation of a post was unpublished. Partition key = postId. */
    public record PostTranslationUnpublished(
            UUID eventId,
            Instant occurredAt,
            UUID workspaceId,
            UUID postId,
            String locale) {
    }
}
