package io.github.imcheyo.dym.identity.adapter.in.web;

import io.github.imcheyo.dym.identity.application.GetCurrentUser;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
class MeController {

    private final GetCurrentUser getCurrentUser;

    MeController(GetCurrentUser getCurrentUser) {
        this.getCurrentUser = getCurrentUser;
    }

    @GetMapping
    MeResponse me(@AuthenticationPrincipal Jwt jwt) {
        return MeResponse.from(getCurrentUser.execute(UUID.fromString(jwt.getSubject())));
    }
}
