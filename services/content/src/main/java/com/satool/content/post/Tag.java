package com.satool.content.post;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** Tag identified by a language-neutral key (e.g. "kafka"). Localized names come later via tag_translation. */
@Entity
@Table(name = "tag")
public class Tag {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false)
    private String key;

    protected Tag() {
    }

    public Tag(UUID workspaceId, String key) {
        this.id = UUID.randomUUID();
        this.workspaceId = workspaceId;
        this.key = key;
    }

    public UUID getId() {
        return id;
    }

    public String getKey() {
        return key;
    }
}
