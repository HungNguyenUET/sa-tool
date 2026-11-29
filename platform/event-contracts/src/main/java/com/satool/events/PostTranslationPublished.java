package com.satool.events;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Emitted by content-service when one translation of a post is published.
 * Consumers must be idempotent on {@code eventId}.
 */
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
