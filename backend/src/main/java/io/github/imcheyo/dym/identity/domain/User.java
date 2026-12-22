package io.github.imcheyo.dym.identity.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record User(UUID id, Email email, String displayName, String passwordHash, Instant createdAt) {

    public User {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(email, "email must not be null");
        Objects.requireNonNull(passwordHash, "passwordHash must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
        displayName = displayName.trim();
    }

    public static User create(Email email, String displayName, String passwordHash, Instant now) {
        return new User(UUID.randomUUID(), email, displayName, passwordHash, now);
    }
}
