package com.satool.discovery.post;

import com.satool.discovery.post.PostViewRepository.Page;
import com.satool.discovery.post.PostViewRepository.PostDetail;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Public, read-only API for readers. */
@RestController
@RequestMapping("/api/v1/discovery/posts")
@Validated
class PublicPostController {

    private static final String LOCALE = "^[a-z]{2}(-[A-Z]{2})?$";

    private final PostViewRepository repository;

    PublicPostController(PostViewRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    Page list(@RequestParam(defaultValue = "vi") @Pattern(regexp = LOCALE) String locale,
              @RequestParam(required = false) String q,
              @RequestParam(required = false) String tag,
              @RequestParam(defaultValue = "0") @Min(0) int page,
              @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return repository.search(locale, q, tag, page, size);
    }

    @GetMapping("/{locale}/{slug}")
    PostDetail get(@PathVariable @Pattern(regexp = LOCALE) String locale, @PathVariable String slug) {
        return repository.findBySlug(locale, slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }
}
