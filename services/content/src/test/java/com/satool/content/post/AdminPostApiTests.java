package com.satool.content.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import com.satool.content.TestcontainersConfiguration;
import com.satool.content.events.PostEvents;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.testcontainers.kafka.KafkaContainer;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class AdminPostApiTests {

    @Value("${local.server.port}")
    int port;

    @Autowired
    KafkaContainer kafka;

    @Autowired
    JsonMapper jsonMapper;

    RestClient http;

    @BeforeEach
    void setUp() {
        http = RestClient.builder().baseUrl("http://localhost:" + port + "/api/v1/content/admin/posts").build();
    }

    @Test
    void createPublishAndRelayEventToKafka() {
        String title = "Thiết kế outbox " + UUID.randomUUID().toString().substring(0, 8);
        Map<?, ?> created = http.post().contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("title", title, "summary", "Tóm tắt", "bodyMarkdown", "# Hello\n\n```mermaid\ngraph LR; A-->B\n```",
                        "tags", List.of("Kafka", "Outbox")))
                .retrieve().body(Map.class);

        String postId = (String) created.get("id");
        assertThat(created.get("tags")).isEqualTo(List.of("kafka", "outbox"));
        Map<?, ?> translation = (Map<?, ?>) ((List<?>) created.get("translations")).getFirst();
        assertThat(translation.get("locale")).isEqualTo("vi");
        assertThat(translation.get("slug")).isEqualTo(title.toLowerCase().replace("ế", "e").replace(' ', '-'));
        assertThat(translation.get("status")).isEqualTo("DRAFT");

        Map<?, ?> published = http.post().uri("/{id}/translations/vi/publish", postId).retrieve().body(Map.class);
        Map<?, ?> publishedTranslation = (Map<?, ?>) ((List<?>) published.get("translations")).getFirst();
        assertThat(publishedTranslation.get("status")).isEqualTo("PUBLISHED");

        List<ConsumerRecord<String, String>> records = consumeFor(postId);
        assertThat(records).hasSize(1);
        ConsumerRecord<String, String> record = records.getFirst();
        assertThat(new String(record.headers().lastHeader("eventType").value(), StandardCharsets.UTF_8))
                .isEqualTo("PostTranslationPublished");
        // jsonb normalizes whitespace and key order, so compare parsed values
        Map<?, ?> payload = jsonMapper.readValue(record.value(), Map.class);
        assertThat(payload.get("locale")).isEqualTo("vi");
        assertThat(payload.get("title")).isEqualTo(title);
        assertThat(payload.get("tags")).isEqualTo(List.of("kafka", "outbox"));
        assertThat(payload.get("eventId")).isNotNull();
    }

    @Test
    void rejectsDuplicateSlugInSameLocale() {
        String slug = "trung-slug-" + UUID.randomUUID().toString().substring(0, 8);
        http.post().contentType(MediaType.APPLICATION_JSON).body(Map.of("title", "A", "slug", slug)).retrieve().toBodilessEntity();

        assertThatThrownBy(() -> http.post().contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("title", "B", "slug", slug)).retrieve().toBodilessEntity())
                .isInstanceOfSatisfying(HttpClientErrorException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void addsEnglishTranslationToExistingPost() {
        Map<?, ?> created = http.post().contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("title", "Bài song ngữ " + UUID.randomUUID().toString().substring(0, 8))).retrieve().body(Map.class);

        Map<?, ?> updated = http.put().uri("/{id}/translations/en", created.get("id")).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("title", "Bilingual post", "slug", "bilingual-" + UUID.randomUUID().toString().substring(0, 8)))
                .retrieve().body(Map.class);

        List<Object> locales = ((List<?>) updated.get("translations")).stream()
                .map(t -> ((Map<?, ?>) t).get("locale")).map(Object.class::cast).toList();
        assertThat(locales).containsExactly("en", "vi");
    }

    private List<ConsumerRecord<String, String>> consumeFor(String postId) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        List<ConsumerRecord<String, String>> found = new ArrayList<>();
        try (var consumer = new KafkaConsumer<String, String>(props)) {
            consumer.subscribe(List.of(PostEvents.TOPIC));
            await().atMost(Duration.ofSeconds(20)).until(() -> {
                consumer.poll(Duration.ofMillis(500)).forEach(r -> {
                    if (postId.equals(r.key())) {
                        found.add(r);
                    }
                });
                return !found.isEmpty();
            });
        }
        return found;
    }
}
