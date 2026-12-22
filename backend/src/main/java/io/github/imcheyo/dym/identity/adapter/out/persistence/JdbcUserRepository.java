package io.github.imcheyo.dym.identity.adapter.out.persistence;

import io.github.imcheyo.dym.identity.application.port.out.UserRepository;
import io.github.imcheyo.dym.identity.domain.Email;
import io.github.imcheyo.dym.identity.domain.EmailAlreadyRegisteredException;
import io.github.imcheyo.dym.identity.domain.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcUserRepository implements UserRepository {

    private static final String SELECT_USER =
        "SELECT id, email, display_name, password_hash, created_at FROM users";

    private final JdbcClient jdbcClient;

    JdbcUserRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jdbcClient.sql("SELECT EXISTS (SELECT 1 FROM users WHERE lower(email) = :email)")
            .param("email", email.value())
            .query(Boolean.class)
            .single();
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return jdbcClient.sql(SELECT_USER + " WHERE lower(email) = :email")
            .param("email", email.value())
            .query(this::mapUser)
            .optional();
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jdbcClient.sql(SELECT_USER + " WHERE id = :id")
            .param("id", id)
            .query(this::mapUser)
            .optional();
    }

    @Override
    public void save(User user) {
        try {
            jdbcClient.sql("""
                            INSERT INTO users (id, email, display_name, password_hash, created_at)
                            VALUES (:id, :email, :displayName, :passwordHash, :createdAt)
                            """)
                .param("id", user.id())
                .param("email", user.email().value())
                .param("displayName", user.displayName())
                .param("passwordHash", user.passwordHash())
                .param("createdAt", OffsetDateTime.ofInstant(user.createdAt(), ZoneOffset.UTC))
                .update();
        } catch (DuplicateKeyException e) {
            throw new EmailAlreadyRegisteredException(user.email());
        }
    }

    private User mapUser(ResultSet rs, int rowNum) throws SQLException {
        return new User(
            rs.getObject("id", UUID.class),
            new Email(rs.getString("email")),
            rs.getString("display_name"),
            rs.getString("password_hash"),
            rs.getObject("created_at", OffsetDateTime.class).toInstant());
    }
}
