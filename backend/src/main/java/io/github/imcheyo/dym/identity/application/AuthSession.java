package io.github.imcheyo.dym.identity.application;

import java.time.Instant;

public record AuthSession(
    String accessToken,
    Instant accessTokenExpiresAt,
    String refreshToken,
    Instant refreshTokenExpiresAt) {
}
