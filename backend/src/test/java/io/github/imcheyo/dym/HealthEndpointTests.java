package io.github.imcheyo.dym;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
class HealthEndpointTests {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void healthReportsUp() {
        assertThat(mvc.get().uri("/actuator/health"))
            .hasStatusOk()
            .bodyJson()
            .extractingPath("$.status")
            .isEqualTo("UP");
    }
}
