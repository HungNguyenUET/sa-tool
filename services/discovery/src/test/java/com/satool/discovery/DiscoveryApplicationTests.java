package com.satool.discovery;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Smoke test: context starts against real PostgreSQL and Flyway migrations validate against JPA. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DiscoveryApplicationTests {

    @Test
    void contextLoads() {
    }
}
