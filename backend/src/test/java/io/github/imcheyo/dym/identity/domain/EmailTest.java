package io.github.imcheyo.dym.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class EmailTest {

    @Test
    void normalizesToTrimmedLowerCase() {
        assertThat(new Email("  Suspiro@Example.COM ").value()).isEqualTo("suspiro@example.com");
    }

    @Test
    void rejectsInvalidFormat() {
        assertThatThrownBy(() -> new Email("not-an-email")).isInstanceOf(IllegalArgumentException.class);
    }
}
