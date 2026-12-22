package io.github.imcheyo.dym.identity.application.port.out;

import io.github.imcheyo.dym.identity.domain.RefreshToken;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    void save(RefreshToken token);
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    void revoke(UUID id, Instant revokedAt);
    void revokeAllForUser(UUID userId, Instant revokedAt);
}
