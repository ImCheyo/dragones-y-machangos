package io.github.imcheyo.dym.identity.adapter.in.web;

import io.github.imcheyo.dym.identity.application.AuthSession;
import java.time.Duration;
import java.time.Instant;

record AccessTokenResponse(String accessToken, String tokenType, long expiresIn) {

    static AccessTokenResponse from(AuthSession session, Instant now) {
        return new AccessTokenResponse(
            session.accessToken(),
            "Bearer",
            Duration.between(now, session.accessTokenExpiresAt()).toSeconds());
    }
}
