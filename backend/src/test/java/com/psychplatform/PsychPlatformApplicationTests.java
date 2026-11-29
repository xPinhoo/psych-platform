package com.psychplatform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Smoke test: the whole Spring context starts and Flyway migrations apply. */
@SpringBootTest
@ActiveProfiles("test")
class PsychPlatformApplicationTests {

    @Test
    void contextLoads() {
    }
}
