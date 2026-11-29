package com.satool.content.post;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PostRepository extends JpaRepository<Post, UUID> {

    @EntityGraph(attributePaths = "translations")
    List<Post> findByWorkspaceIdOrderByUpdatedAtDesc(UUID workspaceId);

    @Query("select count(t) > 0 from PostTranslation t where t.locale = :locale and t.slug = :slug and t.post.id <> :postId")
    boolean slugTakenByOtherPost(String locale, String slug, UUID postId);
}
