package com.satool.content.post;

import com.satool.content.common.ConflictException;
import com.satool.content.common.Defaults;
import com.satool.content.common.NotFoundException;
import com.satool.content.common.Slugs;
import com.satool.content.events.PostEvents.PostTranslationPublished;
import com.satool.content.events.PostEvents.PostTranslationUnpublished;
import com.satool.content.outbox.OutboxWriter;
import com.satool.content.post.PostDtos.CreatePostRequest;
import com.satool.content.post.PostDtos.PostSummary;
import com.satool.content.post.PostDtos.PostView;
import com.satool.content.post.PostDtos.TranslationSummary;
import com.satool.content.post.PostDtos.TranslationView;
import com.satool.content.post.PostDtos.UpsertTranslationRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

    private static final String AGGREGATE_TYPE = "Post";

    private final PostRepository posts;
    private final TagRepository tags;
    private final PostRevisionRepository revisions;
    private final OutboxWriter outbox;
    private final Clock clock;

    PostService(PostRepository posts, TagRepository tags, PostRevisionRepository revisions, OutboxWriter outbox, Clock clock) {
        this.posts = posts;
        this.tags = tags;
        this.revisions = revisions;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    public PostView create(CreatePostRequest request) {
        Instant now = clock.instant();
        String locale = request.locale() == null ? Defaults.DEFAULT_LOCALE : request.locale();
        Post post = new Post(Defaults.WORKSPACE_ID, Defaults.AUTHOR_ID, locale, now);
        posts.save(post);
        applyTranslation(post, locale, request.title(), request.slug(), request.summary(), request.bodyMarkdown(), request.tags(), now);
        return toView(post);
    }

    @Transactional
    public PostView upsertTranslation(UUID postId, String locale, UpsertTranslationRequest request) {
        Instant now = clock.instant();
        Post post = load(postId);
        applyTranslation(post, locale, request.title(), request.slug(), request.summary(), request.bodyMarkdown(), request.tags(), now);
        // Editing a published translation re-publishes it so the read model stays current.
        post.translation(locale)
                .filter(t -> t.getStatus() == PublicationStatus.PUBLISHED)
                .ifPresent(t -> emitPublished(post, t, now));
        return toView(post);
    }

    @Transactional
    public PostView publish(UUID postId, String locale) {
        Instant now = clock.instant();
        Post post = load(postId);
        PostTranslation t = translationOf(post, locale);
        t.publish(now);
        post.touch(now);
        emitPublished(post, t, now);
        return toView(post);
    }

    @Transactional
    public PostView unpublish(UUID postId, String locale) {
        Instant now = clock.instant();
        Post post = load(postId);
        PostTranslation t = translationOf(post, locale);
        t.unpublish(now);
        post.touch(now);
        UUID eventId = UUID.randomUUID();
        outbox.append(eventId, AGGREGATE_TYPE, post.getId(),
                new PostTranslationUnpublished(eventId, now, post.getWorkspaceId(), post.getId(), locale), now);
        return toView(post);
    }

    @Transactional(readOnly = true)
    public PostView get(UUID postId) {
        return toView(load(postId));
    }

    @Transactional(readOnly = true)
    public List<PostSummary> list() {
        return posts.findByWorkspaceIdOrderByUpdatedAtDesc(Defaults.WORKSPACE_ID).stream()
                .map(p -> new PostSummary(p.getId(),
                        p.getTranslations().stream()
                                .sorted(Comparator.comparing(PostTranslation::getLocale))
                                .map(t -> new TranslationSummary(t.getLocale(), t.getTitle(), t.getStatus()))
                                .toList(),
                        p.getUpdatedAt()))
                .toList();
    }

    private void applyTranslation(Post post, String locale, String title, String requestedSlug, String summary,
                                  String body, List<String> tagKeys, Instant now) {
        String slug = (requestedSlug == null || requestedSlug.isBlank()) ? Slugs.from(title) : requestedSlug.trim();
        if (!Slugs.VALID.matcher(slug).matches()) {
            throw new ConflictException("Slug '%s' is invalid: use lowercase letters, digits and single dashes".formatted(slug));
        }
        if (posts.slugTakenByOtherPost(locale, slug, post.getId())) {
            throw new ConflictException("Slug '%s' is already used in locale '%s'".formatted(slug, locale));
        }
        String newBody = body == null ? "" : body;
        String oldBody = post.translation(locale).map(PostTranslation::getBodyMarkdown).orElse(null);
        post.upsertTranslation(locale, slug, title.trim(), summary, newBody, now);
        if (!newBody.equals(oldBody)) {
            int next = revisions.latestVersion(post.getId(), locale) + 1;
            posts.flush(); // translation row must exist before its revision (FK)
            revisions.save(new PostRevision(post.getId(), locale, next, newBody, now));
        }
        if (tagKeys != null) {
            post.replaceTags(resolveTags(tagKeys), now);
        }
    }

    private Set<Tag> resolveTags(List<String> rawKeys) {
        Set<String> keys = rawKeys.stream()
                .map(k -> Slugs.from(k.toLowerCase(Locale.ROOT)))
                .filter(k -> !k.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (keys.isEmpty()) {
            return Set.of();
        }
        Set<Tag> result = new LinkedHashSet<>(tags.findByWorkspaceIdAndKeyIn(Defaults.WORKSPACE_ID, keys));
        Set<String> existing = new HashSet<>();
        result.forEach(t -> existing.add(t.getKey()));
        keys.stream().filter(k -> !existing.contains(k))
                .forEach(k -> result.add(tags.save(new Tag(Defaults.WORKSPACE_ID, k))));
        return result;
    }

    private void emitPublished(Post post, PostTranslation t, Instant now) {
        UUID eventId = UUID.randomUUID();
        List<String> tagKeys = post.getTags().stream().map(Tag::getKey).sorted().toList();
        outbox.append(eventId, AGGREGATE_TYPE, post.getId(), new PostTranslationPublished(
                eventId, now, post.getWorkspaceId(), post.getId(), t.getLocale(), t.getSlug(), t.getTitle(),
                t.getSummary(), t.getBodyMarkdown(), tagKeys, null, null, t.getPublishedAt()), now);
    }

    private Post load(UUID postId) {
        return posts.findById(postId).orElseThrow(() -> new NotFoundException("Post %s not found".formatted(postId)));
    }

    private PostTranslation translationOf(Post post, String locale) {
        return post.translation(locale).orElseThrow(
                () -> new NotFoundException("Post %s has no '%s' translation".formatted(post.getId(), locale)));
    }

    private PostView toView(Post post) {
        return new PostView(post.getId(), post.getDefaultLocale(),
                post.getTags().stream().map(Tag::getKey).sorted().toList(),
                post.getTranslations().stream()
                        .sorted(Comparator.comparing(PostTranslation::getLocale))
                        .map(t -> new TranslationView(t.getLocale(), t.getSlug(), t.getTitle(), t.getSummary(),
                                t.getBodyMarkdown(), t.getStatus(), t.getPublishedAt(), t.getUpdatedAt()))
                        .toList(),
                post.getCreatedAt(), post.getUpdatedAt());
    }
}
