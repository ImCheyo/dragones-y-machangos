package io.github.imcheyo.dym.identity.application.port.out;

import java.time.Instant;

public record AccessToken(String value, Instant expiresAt) {
}
