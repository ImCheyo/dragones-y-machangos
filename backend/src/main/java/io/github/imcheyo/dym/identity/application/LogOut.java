package io.github.imcheyo.dym.identity.application;

import io.github.imcheyo.dym.identity.application.port.out.RefreshTokenRepository;
import io.github.imcheyo.dym.identity.domain.RefreshTokenSecret;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LogOut {

    private final RefreshTokenRepository refreshTokens;
    private final Clock clock;

    public LogOut(RefreshTokenRepository refreshTokens, Clock clock) {
        this.refreshTokens = refreshTokens;
        this.clock = clock;
    }

    @Transactional
    public void execute(String rawRefreshToken) {
        refreshTokens.findByTokenHash(RefreshTokenSecret.hash(rawRefreshToken))
            .filter(token -> !token.isRevoked())
            .ifPresent(token -> refreshTokens.revoke(token.id(), clock.instant()));
    }
}
