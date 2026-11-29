package com.satool.discovery.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import com.satool.discovery.TestcontainersConfiguration;
import com.satool.discovery.events.ContentPostEvents;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class ContentEventsToPublicApiTests {

    @Value("${local.server.port}")
    int port;

    @Autowired
    KafkaTemplate<String, String> kafka;

    RestClient http;

    @BeforeEach
    void setUp() {
        http = RestClient.builder().baseUrl("http://localhost:" + port + "/api/v1/discovery/posts").build();
    }

    @Test
    void publishedEventBecomesReadableAndSearchableWithoutAccents() throws Exception {
        UUID postId = UUID.randomUUID();
        String slug = "thiet-ke-he-thong-" + postId.toString().substring(0, 8);
        String eventId = UUID.randomUUID().toString();
        String published = publishedJson(eventId, postId, slug, "Thiết kế hệ thống phân tán", "\"futureField\": 42,");

        send(postId, "PostTranslationPublished", published);
        send(postId, "PostTranslationPublished", published); // duplicate delivery must be harmless

        Map<?, ?> detail = await().atMost(Duration.ofSeconds(20)).ignoreExceptions()
                .until(() -> http.get().uri("/vi/{slug}", slug).retrieve().body(Map.class), d -> d != null);
        assertThat(detail.get("title")).isEqualTo("Thiết kế hệ thống phân tán");
        assertThat(detail.get("bodyMarkdown")).isEqualTo("# Nội dung");
        assertThat(detail.get("tags")).isEqualTo(List.of("kafka", "outbox"));

        Map<?, ?> search = http.get().uri(b -> b.queryParam("locale", "vi").queryParam("q", "thiet ke phan tan").build())
                .retrieve().body(Map.class);
        assertThat(slugs(search)).contains(slug);

        Map<?, ?> byTag = http.get().uri(b -> b.queryParam("locale", "vi").queryParam("tag", "outbox").build())
                .retrieve().body(Map.class);
        assertThat(slugs(byTag)).contains(slug);
    }

    @Test
    void unpublishedEventRemovesPostFromPublicApi() throws Exception {
        UUID postId = UUID.randomUUID();
        String slug = "se-bi-go-" + postId.toString().substring(0, 8);
        send(postId, "PostTranslationPublished", publishedJson(UUID.randomUUID().toString(), postId, slug, "Sẽ bị gỡ", ""));
        await().atMost(Duration.ofSeconds(20)).ignoreExceptions()
                .until(() -> http.get().uri("/vi/{slug}", slug).retrieve().body(Map.class), d -> d != null);

        send(postId, "PostTranslationUnpublished", """
                {"eventId": "%s", "occurredAt": "2026-11-29T08:00:00Z",
                 "workspaceId": "00000000-0000-0000-0000-000000000001", "postId": "%s", "locale": "vi"}
                """.formatted(UUID.randomUUID(), postId));

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThatThrownBy(() -> http.get().uri("/vi/{slug}", slug).retrieve().body(Map.class))
                        .isInstanceOfSatisfying(HttpClientErrorException.class,
                                e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND)));
    }

    private static List<Object> slugs(Map<?, ?> page) {
        return ((List<?>) page.get("items")).stream().map(i -> ((Map<?, ?>) i).get("slug")).map(Object.class::cast).toList();
    }

    private void send(UUID postId, String type, String json) throws Exception {
        var record = new ProducerRecord<>(ContentPostEvents.TOPIC, postId.toString(), json);
        record.headers().add("eventType", type.getBytes(StandardCharsets.UTF_8));
        kafka.send(record).get();
    }

    private static String publishedJson(String eventId, UUID postId, String slug, String title, String extra) {
        return """
                {"eventId": "%s", "occurredAt": "2026-11-29T08:00:00Z", %s
                 "workspaceId": "00000000-0000-0000-0000-000000000001", "postId": "%s", "locale": "vi",
                 "slug": "%s", "title": "%s", "summary": "Tóm tắt", "bodyMarkdown": "# Nội dung",
                 "tags": ["kafka", "outbox"], "seriesId": null, "seriesOrder": null,
                 "publishedAt": "2026-11-29T08:00:00Z"}
                """.formatted(eventId, extra, postId, slug, title);
    }
}
