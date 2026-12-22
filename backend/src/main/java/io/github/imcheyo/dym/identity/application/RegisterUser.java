package io.github.imcheyo.dym.identity.application;

import io.github.imcheyo.dym.identity.application.port.out.PasswordHasher;
import io.github.imcheyo.dym.identity.application.port.out.UserRepository;
import io.github.imcheyo.dym.identity.domain.Email;
import io.github.imcheyo.dym.identity.domain.EmailAlreadyRegisteredException;
import io.github.imcheyo.dym.identity.domain.User;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUser {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final SessionIssuer sessions;
    private final Clock clock;

    public RegisterUser(UserRepository users, PasswordHasher passwordHasher, SessionIssuer sessions, Clock clock) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.sessions = sessions;
        this.clock = clock;
    }

    @Transactional
    public AuthSession execute(String email, String displayName, String password) {
        Email normalizedEmail = new Email(email);
        if (users.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException(normalizedEmail);
        }
        User user = User.create(normalizedEmail, displayName, passwordHasher.hash(password), clock.instant());
        users.save(user);
        return sessions.start(user);
    }
}
