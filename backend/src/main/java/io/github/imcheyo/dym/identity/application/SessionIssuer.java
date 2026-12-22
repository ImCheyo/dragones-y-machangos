package io.github.imcheyo.dym.identity.application;

import io.github.imcheyo.dym.identity.application.port.out.AccessToken;
import io.github.imcheyo.dym.identity.application.port.out.AccessTokenIssuer;
import io.github.imcheyo.dym.identity.application.port.out.RefreshTokenRepository;
import io.github.imcheyo.dym.identity.domain.RefreshToken;
import io.github.imcheyo.dym.identity.domain.RefreshTokenSecret;
import io.github.imcheyo.dym.identity.domain.User;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class SessionIssuer {

    public static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(30);

    private final AccessTokenIssuer accessTokens;
    private final RefreshTokenRepository refreshTokens;
    private final Clock clock;

    public SessionIssuer(AccessTokenIssuer accessTokens, RefreshTokenRepository refreshTokens, Clock clock) {
        this.accessTokens = accessTokens;
        this.refreshTokens = refreshTokens;
        this.clock = clock;
    }

    public AuthSession start(User user) {
        Instant now = clock.instant();
        AccessToken accessToken = accessTokens.issue(user, now);
        String rawRefreshToken = RefreshTokenSecret.generate();
        RefreshToken refreshToken = new RefreshToken(
            UUID.randomUUID(),
            user.id(),
            RefreshTokenSecret.hash(rawRefreshToken),
            now.plus(REFRESH_TOKEN_TTL),
            null);
        refreshTokens.save(refreshToken);
        return new AuthSession(
            accessToken.value(), accessToken.expiresAt(),
            rawRefreshToken, refreshToken.expiresAt());
    }
}
