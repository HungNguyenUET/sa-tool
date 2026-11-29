package com.satool.discovery.post;

import com.satool.discovery.events.ContentPostEvents.PostTranslationPublished;
import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Plain SQL on the read model: upserts and FTS queries are clearer here than through JPA. */
@Repository
public class PostViewRepository {

    private final JdbcClient jdbc;

    PostViewRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Returns false when the event was already applied (idempotent consumer, ADR-0006). */
    public boolean markProcessed(UUID eventId) {
        return jdbc.sql("insert into processed_event (event_id) values (:id) on conflict do nothing")
                .param("id", eventId).update() == 1;
    }

    public void upsert(PostTranslationPublished e) {
        jdbc.sql("""
                insert into post_view (post_id, locale, workspace_id, slug, title, summary, body_md, tags,
                                       series_id, series_order, published_at, search_vector)
                values (:postId, :locale, :workspaceId, :slug, :title, :summary, :body, :tags,
                        :seriesId, :seriesOrder, :publishedAt, %s)
                on conflict (post_id, locale) do update set
                    slug = excluded.slug, title = excluded.title, summary = excluded.summary,
                    body_md = excluded.body_md, tags = excluded.tags, series_id = excluded.series_id,
                    series_order = excluded.series_order, published_at = excluded.published_at,
                    search_vector = excluded.search_vector
                """.formatted(SEARCH_VECTOR))
                .param("postId", e.postId())
                .param("locale", e.locale())
                .param("workspaceId", e.workspaceId())
                .param("slug", e.slug())
                .param("title", e.title())
                .param("summary", e.summary())
                .param("body", e.bodyMarkdown() == null ? "" : e.bodyMarkdown())
                .param("tags", e.tags() == null ? new String[0] : e.tags().toArray(String[]::new))
                .param("seriesId", e.seriesId())
                .param("seriesOrder", e.seriesOrder())
                .param("publishedAt", Timestamp.from(e.publishedAt()))
                .param("cfg", TextSearch.configFor(e.locale()))
                .update();
    }

    public void delete(UUID postId, String locale) {
        jdbc.sql("delete from post_view where post_id = :postId and locale = :locale")
                .param("postId", postId).param("locale", locale).update();
    }

    public Page search(String locale, String query, String tag, int page, int size) {
        boolean hasQuery = query != null && !query.isBlank();
        String where = """
                where locale = :locale
                  and (cast(:tag as text) is null or :tag = any(tags))
                """ + (hasQuery ? " and search_vector @@ websearch_to_tsquery(cast(:cfg as regconfig), unaccent(:q))" : "");
        String order = hasQuery
                ? "order by ts_rank(search_vector, websearch_to_tsquery(cast(:cfg as regconfig), unaccent(:q))) desc, published_at desc"
                : "order by published_at desc";

        var countSpec = jdbc.sql("select count(*) from post_view " + where)
                .param("locale", locale).param("tag", tag);
        var listSpec = jdbc.sql("""
                select post_id, locale, slug, title, summary, tags, published_at
                from post_view
                """ + where + order + " limit :limit offset :offset")
                .param("locale", locale).param("tag", tag)
                .param("limit", size).param("offset", page * size);
        if (hasQuery) {
            String cfg = TextSearch.configFor(locale);
            countSpec = countSpec.param("cfg", cfg).param("q", query);
            listSpec = listSpec.param("cfg", cfg).param("q", query);
        }
        long total = countSpec.query(Long.class).single();
        List<PostSummary> items = listSpec.query((rs, n) -> new PostSummary(
                rs.getObject("post_id", UUID.class), rs.getString("locale"), rs.getString("slug"),
                rs.getString("title"), rs.getString("summary"), tags(rs.getArray("tags")),
                instant(rs, "published_at"))).list();
        return new Page(items, page, size, total);
    }

    public Optional<PostDetail> findBySlug(String locale, String slug) {
        return jdbc.sql("""
                        select post_id, locale, slug, title, summary, body_md, tags, published_at
                        from post_view where locale = :locale and slug = :slug
                        """)
                .param("locale", locale).param("slug", slug)
                .query((rs, n) -> new PostDetail(
                        rs.getObject("post_id", UUID.class), rs.getString("locale"), rs.getString("slug"),
                        rs.getString("title"), rs.getString("summary"), rs.getString("body_md"),
                        tags(rs.getArray("tags")), instant(rs, "published_at")))
                .optional();
    }

    /** Title weighs most, then summary, then body. unaccent lets "thiet ke" match "thiết kế". */
    private static final String SEARCH_VECTOR = """
            setweight(to_tsvector(cast(:cfg as regconfig), unaccent(coalesce(:title, ''))), 'A')
            || setweight(to_tsvector(cast(:cfg as regconfig), unaccent(coalesce(:summary, ''))), 'B')
            || setweight(to_tsvector(cast(:cfg as regconfig), unaccent(coalesce(:body, ''))), 'C')""";

    private static List<String> tags(Array array) throws SQLException {
        return array == null ? List.of() : Arrays.asList((String[]) array.getArray());
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp ts = rs.getTimestamp(column);
        return ts == null ? null : ts.toInstant();
    }

    public record PostSummary(UUID postId, String locale, String slug, String title, String summary,
                              List<String> tags, Instant publishedAt) {
    }

    public record PostDetail(UUID postId, String locale, String slug, String title, String summary,
                             String bodyMarkdown, List<String> tags, Instant publishedAt) {
    }

    public record Page(List<PostSummary> items, int page, int size, long total) {
    }
}
