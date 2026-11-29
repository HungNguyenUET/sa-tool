package com.satool.content.post;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Aggregate root. A post holds one translation per locale; each translation is published on its own (ADR-0005). */
@Entity
@Table(name = "post")
public class Post {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @Column(name = "default_locale", nullable = false)
    private String defaultLocale;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version; // wrapper type: null tells Spring Data the entity is new (assigned UUID id)

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PostTranslation> translations = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "post_tag",
            joinColumns = @JoinColumn(name = "post_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new LinkedHashSet<>();

    protected Post() {
    }

    public Post(UUID workspaceId, UUID authorId, String defaultLocale, Instant now) {
        this.id = UUID.randomUUID();
        this.workspaceId = workspaceId;
        this.authorId = authorId;
        this.defaultLocale = defaultLocale;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Optional<PostTranslation> translation(String locale) {
        return translations.stream().filter(t -> t.getLocale().equals(locale)).findFirst();
    }

    public PostTranslation upsertTranslation(String locale, String slug, String title, String summary,
                                             String bodyMarkdown, Instant now) {
        PostTranslation t = translation(locale).orElseGet(() -> {
            PostTranslation created = new PostTranslation(this, locale);
            translations.add(created);
            return created;
        });
        t.edit(slug, title, summary, bodyMarkdown, now);
        touch(now);
        return t;
    }

    public void replaceTags(Set<Tag> newTags, Instant now) {
        tags.clear();
        tags.addAll(newTags);
        touch(now);
    }

    public void touch(Instant now) {
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getAuthorId() {
        return authorId;
    }

    public String getDefaultLocale() {
        return defaultLocale;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<PostTranslation> getTranslations() {
        return translations;
    }

    public Set<Tag> getTags() {
        return tags;
    }
}
