package io.github.imcheyo.dym.identity.application;

import io.github.imcheyo.dym.identity.application.port.out.RefreshTokenRepository;
import io.github.imcheyo.dym.identity.application.port.out.UserRepository;
import io.github.imcheyo.dym.identity.domain.InvalidRefreshTokenException;
import io.github.imcheyo.dym.identity.domain.RefreshToken;
import io.github.imcheyo.dym.identity.domain.RefreshTokenSecret;
import io.github.imcheyo.dym.identity.domain.User;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshSession {

    private final RefreshTokenRepository refreshTokens;
    private final UserRepository users;
    private final SessionIssuer sessions;
    private final Clock clock;

    public RefreshSession(RefreshTokenRepository refreshTokens, UserRepository users, SessionIssuer sessions, Clock clock) {
        this.refreshTokens = refreshTokens;
        this.users = users;
        this.sessions = sessions;
        this.clock = clock;
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public AuthSession execute(String rawRefreshToken) {
        RefreshToken current = refreshTokens.findByTokenHash(RefreshTokenSecret.hash(rawRefreshToken))
            .orElseThrow(InvalidRefreshTokenException::new);
        Instant now = clock.instant();

        if (current.isRevoked()) {
            refreshTokens.revokeAllForUser(current.userId(), now);
            throw new InvalidRefreshTokenException();
        }
        if (current.isExpiredAt(now)) {
            throw new InvalidRefreshTokenException();
        }

        refreshTokens.revoke(current.id(), now);
        User user = users.findById(current.userId()).orElseThrow(InvalidRefreshTokenException::new);
        return sessions.start(user);
    }
}
