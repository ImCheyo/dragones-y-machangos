package io.github.imcheyo.dym.info;

import io.github.imcheyo.dym.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AppInfoEndpointTests {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void returnsWelcomeMessageFromDatabase() {
        assertThat(mvc.get().uri("/api/info"))
            .hasStatusOk()
            .bodyJson()
            .extractingPath("$.message")
            .isEqualTo("¡Bienvenidos a Dragones y Machangos!");
    }
}
