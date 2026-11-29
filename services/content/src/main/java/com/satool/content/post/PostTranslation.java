package com.satool.content.post;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "post_translation")
@IdClass(PostTranslationId.class)
public class PostTranslation {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private Post post;

    @Id
    @Column(name = "locale")
    private String locale;

    @Column(nullable = false)
    private String slug;

    @Column(nullable = false)
    private String title;

    private String summary;

    @Column(name = "body_md", nullable = false)
    private String bodyMarkdown = "";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PublicationStatus status = PublicationStatus.DRAFT;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PostTranslation() {
    }

    PostTranslation(Post post, String locale) {
        this.post = post;
        this.locale = locale;
    }

    /** Returns true when the body changed, so the caller can store a revision. */
    boolean edit(String slug, String title, String summary, String bodyMarkdown, Instant now) {
        boolean bodyChanged = !bodyMarkdown.equals(this.bodyMarkdown);
        this.slug = slug;
        this.title = title;
        this.summary = summary;
        this.bodyMarkdown = bodyMarkdown;
        this.updatedAt = now;
        return bodyChanged;
    }

    void publish(Instant now) {
        if (status == PublicationStatus.DRAFT) {
            status = PublicationStatus.PUBLISHED;
            publishedAt = publishedAt == null ? now : publishedAt;
        }
        updatedAt = now;
    }

    void unpublish(Instant now) {
        status = PublicationStatus.DRAFT;
        updatedAt = now;
    }

    public Post getPost() {
        return post;
    }

    public String getLocale() {
        return locale;
    }

    public String getSlug() {
        return slug;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public String getBodyMarkdown() {
        return bodyMarkdown;
    }

    public PublicationStatus getStatus() {
        return status;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
