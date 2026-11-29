package com.satool.content.post;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PostRevisionRepository extends JpaRepository<PostRevision, Long> {

    @Query("select coalesce(max(r.version), 0) from PostRevision r where r.postId = :postId and r.locale = :locale")
    int latestVersion(UUID postId, String locale);
}
