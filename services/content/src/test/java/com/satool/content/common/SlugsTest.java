package com.satool.content.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SlugsTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Thiết kế hệ thống phân tán | thiet-ke-he-thong-phan-tan",
            "Đường đi của một request   | duong-di-cua-mot-request",
            "Kafka vs RabbitMQ: chọn gì? | kafka-vs-rabbitmq-chon-gi",
            "  --C4 Model--  | c4-model",
    })
    void buildsAsciiSlugs(String title, String expected) {
        assertThat(Slugs.from(title)).isEqualTo(expected);
        assertThat(Slugs.VALID.matcher(expected).matches()).isTrue();
    }
}
