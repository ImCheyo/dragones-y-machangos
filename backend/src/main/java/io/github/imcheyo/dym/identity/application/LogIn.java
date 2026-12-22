package io.github.imcheyo.dym.identity.application;

import io.github.imcheyo.dym.identity.application.port.out.PasswordHasher;
import io.github.imcheyo.dym.identity.application.port.out.UserRepository;
import io.github.imcheyo.dym.identity.domain.Email;
import io.github.imcheyo.dym.identity.domain.InvalidCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LogIn {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final SessionIssuer sessions;

    public LogIn(UserRepository users, PasswordHasher passwordHasher, SessionIssuer sessions) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.sessions = sessions;
    }

    @Transactional
    public AuthSession execute(String email, String password) {
        return users.findByEmail(new Email(email))
            .filter(user -> passwordHasher.matches(password, user.passwordHash()))
            .map(sessions::start)
            .orElseThrow(InvalidCredentialsException::new);
    }
}
