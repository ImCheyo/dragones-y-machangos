package io.github.imcheyo.dym.identity.adapter.in.web;

import io.github.imcheyo.dym.identity.application.SessionIssuer;
import org.springframework.http.ResponseCookie;

final class RefreshTokenCookies {

    static final String NAME = "dym_refresh";
    private static final String PATH = "/api/auth";

    private RefreshTokenCookies() {
    }

    static ResponseCookie create(String rawToken) {
        return base(rawToken).maxAge(SessionIssuer.REFRESH_TOKEN_TTL).build();
    }

    static ResponseCookie clear() {
        return base("").maxAge(0).build();
    }

    private static ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(NAME, value)
            .httpOnly(true)
            .secure(true)
            .sameSite("Strict")
            .path(PATH);
    }
}
