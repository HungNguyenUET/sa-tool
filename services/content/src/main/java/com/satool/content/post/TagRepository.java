package com.satool.content.post;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, UUID> {

    List<Tag> findByWorkspaceIdAndKeyIn(UUID workspaceId, Collection<String> keys);
}
