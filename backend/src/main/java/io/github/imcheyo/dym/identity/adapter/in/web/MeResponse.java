package io.github.imcheyo.dym.identity.adapter.in.web;

import io.github.imcheyo.dym.identity.domain.User;
import java.util.UUID;

record MeResponse(UUID id, String email, String displayName) {

    static MeResponse from(User user) {
        return new MeResponse(user.id(), user.email().value(), user.displayName());
    }
}
