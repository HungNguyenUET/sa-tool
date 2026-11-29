package com.satool.content.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Request and response bodies of the admin API. */
public final class PostDtos {

    private PostDtos() {
    }

    public static final String LOCALE_REGEX = "^[a-z]{2}(-[A-Z]{2})?$";

    public record CreatePostRequest(
            @Pattern(regexp = LOCALE_REGEX) String locale,
            @NotBlank @Size(max = 300) String title,
            @Size(max = 200) String slug,
            @Size(max = 1000) String summary,
            String bodyMarkdown,
            List<@NotBlank @Size(max = 100) String> tags) {
    }

    public record UpsertTranslationRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 200) String slug,
            @Size(max = 1000) String summary,
            String bodyMarkdown,
            List<@NotBlank @Size(max = 100) String> tags) {
    }

    public record TranslationView(
            String locale,
            String slug,
            String title,
            String summary,
            String bodyMarkdown,
            PublicationStatus status,
            Instant publishedAt,
            Instant updatedAt) {
    }

    public record PostView(
            UUID id,
            String defaultLocale,
            List<String> tags,
            List<TranslationView> translations,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record TranslationSummary(String locale, String title, PublicationStatus status) {
    }

    public record PostSummary(UUID id, List<TranslationSummary> translations, Instant updatedAt) {
    }
}
