package io.github.imcheyo.dym.identity.adapter.out.persistence;

import io.github.imcheyo.dym.identity.application.port.out.RefreshTokenRepository;
import io.github.imcheyo.dym.identity.domain.RefreshToken;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcRefreshTokenRepository implements RefreshTokenRepository {

    private final JdbcClient jdbcClient;

    JdbcRefreshTokenRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public void save(RefreshToken token) {
        jdbcClient.sql("""
                        INSERT INTO refresh_tokens (id, user_id, token_hash, expires_at)
                        VALUES (:id, :userId, :tokenHash, :expiresAt)
                        """)
            .param("id", token.id())
            .param("userId", token.userId())
            .param("tokenHash", token.tokenHash())
            .param("expiresAt", toOffsetDateTime(token.expiresAt()))
            .update();
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return jdbcClient.sql("""
                        SELECT id, user_id, token_hash, expires_at, revoked_at
                        FROM refresh_tokens
                        WHERE token_hash = :tokenHash
                        """)
            .param("tokenHash", tokenHash)
            .query(this::mapToken)
            .optional();
    }

    @Override
    public void revoke(UUID id, Instant revokedAt) {
        jdbcClient.sql("UPDATE refresh_tokens SET revoked_at = :revokedAt WHERE id = :id")
            .param("revokedAt", toOffsetDateTime(revokedAt))
            .param("id", id)
            .update();
    }

    @Override
    public void revokeAllForUser(UUID userId, Instant revokedAt) {
        jdbcClient.sql("""
                        UPDATE refresh_tokens SET revoked_at = :revokedAt
                        WHERE user_id = :userId AND revoked_at IS NULL
                        """)
            .param("revokedAt", toOffsetDateTime(revokedAt))
            .param("userId", userId)
            .update();
    }

    private RefreshToken mapToken(ResultSet rs, int rowNum) throws SQLException {
        OffsetDateTime revokedAt = rs.getObject("revoked_at", OffsetDateTime.class);
        return new RefreshToken(
            rs.getObject("id", UUID.class),
            rs.getObject("user_id", UUID.class),
            rs.getString("token_hash"),
            rs.getObject("expires_at", OffsetDateTime.class).toInstant(),
            revokedAt == null ? null : revokedAt.toInstant());
    }

    private static OffsetDateTime toOffsetDateTime(Instant instant) {
        return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
