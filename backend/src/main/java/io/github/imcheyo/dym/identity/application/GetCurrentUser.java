package io.github.imcheyo.dym.identity.application;

import io.github.imcheyo.dym.identity.application.port.out.UserRepository;
import io.github.imcheyo.dym.identity.domain.User;
import io.github.imcheyo.dym.identity.domain.UserNotFoundException;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class GetCurrentUser {

    private final UserRepository users;

    public GetCurrentUser(UserRepository users) {
        this.users = users;
    }

    public User execute(UUID userId) {
        return users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }
}
