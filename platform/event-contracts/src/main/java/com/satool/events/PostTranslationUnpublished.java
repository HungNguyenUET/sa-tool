package com.satool.events;

import java.time.Instant;
import java.util.UUID;

/** Emitted by content-service when one translation of a post is unpublished. */
public record PostTranslationUnpublished(
        UUID eventId,
        Instant occurredAt,
        UUID workspaceId,
        UUID postId,
        String locale) {
}
