package com.satool.content.post;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "post_revision")
public class PostRevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "post_id", nullable = false)
    private UUID postId;

    @Column(nullable = false)
    private String locale;

    @Column(nullable = false)
    private int version;

    @Column(name = "body_md", nullable = false)
    private String bodyMarkdown;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PostRevision() {
    }

    public PostRevision(UUID postId, String locale, int version, String bodyMarkdown, Instant createdAt) {
        this.postId = postId;
        this.locale = locale;
        this.version = version;
        this.bodyMarkdown = bodyMarkdown;
        this.createdAt = createdAt;
    }
}
