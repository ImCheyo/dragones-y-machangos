package io.github.imcheyo.dym.identity.application.port.out;

import io.github.imcheyo.dym.identity.domain.Email;
import io.github.imcheyo.dym.identity.domain.User;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    boolean existsByEmail(Email email);
    Optional<User> findByEmail(Email email);
    Optional<User> findById(UUID id);
    void save(User user);
}
