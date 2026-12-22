package io.github.imcheyo.dym.identity.application.port.out;

import io.github.imcheyo.dym.identity.domain.User;
import java.time.Instant;

public interface AccessTokenIssuer {
    AccessToken issue(User user, Instant issuedAt);
}
