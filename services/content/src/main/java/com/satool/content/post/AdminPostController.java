package com.satool.content.post;

import com.satool.content.post.PostDtos.CreatePostRequest;
import com.satool.content.post.PostDtos.PostSummary;
import com.satool.content.post.PostDtos.PostView;
import com.satool.content.post.PostDtos.UpsertTranslationRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Author-facing API. NOT protected yet: the gateway will require a JWT on /admin/** once identity is wired (ADR-0002).
 */
@RestController
@RequestMapping("/api/v1/content/admin/posts")
@Validated
class AdminPostController {

    private final PostService service;

    AdminPostController(PostService service) {
        this.service = service;
    }

    @GetMapping
    List<PostSummary> list() {
        return service.list();
    }

    @PostMapping
    ResponseEntity<PostView> create(@Valid @RequestBody CreatePostRequest request) {
        PostView created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/content/admin/posts/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    PostView get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PutMapping("/{id}/translations/{locale}")
    PostView upsertTranslation(@PathVariable UUID id,
                               @PathVariable @Pattern(regexp = PostDtos.LOCALE_REGEX) String locale,
                               @Valid @RequestBody UpsertTranslationRequest request) {
        return service.upsertTranslation(id, locale, request);
    }

    @PostMapping("/{id}/translations/{locale}/publish")
    PostView publish(@PathVariable UUID id, @PathVariable @Pattern(regexp = PostDtos.LOCALE_REGEX) String locale) {
        return service.publish(id, locale);
    }

    @PostMapping("/{id}/translations/{locale}/unpublish")
    PostView unpublish(@PathVariable UUID id, @PathVariable @Pattern(regexp = PostDtos.LOCALE_REGEX) String locale) {
        return service.unpublish(id, locale);
    }
}
