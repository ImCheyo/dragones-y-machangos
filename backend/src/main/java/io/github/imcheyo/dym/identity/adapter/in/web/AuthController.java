package io.github.imcheyo.dym.identity.adapter.in.web;

import io.github.imcheyo.dym.identity.application.AuthSession;
import io.github.imcheyo.dym.identity.application.LogIn;
import io.github.imcheyo.dym.identity.application.LogOut;
import io.github.imcheyo.dym.identity.application.RefreshSession;
import io.github.imcheyo.dym.identity.application.RegisterUser;
import io.github.imcheyo.dym.identity.domain.InvalidRefreshTokenException;
import jakarta.validation.Valid;
import java.time.Clock;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {

    private final RegisterUser registerUser;
    private final LogIn logIn;
    private final RefreshSession refreshSession;
    private final LogOut logOut;
    private final Clock clock;

    AuthController(RegisterUser registerUser, LogIn logIn, RefreshSession refreshSession, LogOut logOut, Clock clock) {
        this.registerUser = registerUser;
        this.logIn = logIn;
        this.refreshSession = refreshSession;
        this.logOut = logOut;
        this.clock = clock;
    }

    @PostMapping("/register")
    ResponseEntity<AccessTokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthSession session = registerUser.execute(request.email(), request.displayName(), request.password());
        return withSession(HttpStatus.CREATED, session);
    }

    @PostMapping("/login")
    ResponseEntity<AccessTokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return withSession(HttpStatus.OK, logIn.execute(request.email(), request.password()));
    }

    @PostMapping("/refresh")
    ResponseEntity<AccessTokenResponse> refresh(
        @CookieValue(name = RefreshTokenCookies.NAME, required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }
        return withSession(HttpStatus.OK, refreshSession.execute(refreshToken));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(
        @CookieValue(name = RefreshTokenCookies.NAME, required = false) String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            logOut.execute(refreshToken);
        }
        return ResponseEntity.noContent()
            .header(HttpHeaders.SET_COOKIE, RefreshTokenCookies.clear().toString())
            .build();
    }

    private ResponseEntity<AccessTokenResponse> withSession(HttpStatus status, AuthSession session) {
        return ResponseEntity.status(status)
            .header(HttpHeaders.SET_COOKIE, RefreshTokenCookies.create(session.refreshToken()).toString())
            .body(AccessTokenResponse.from(session, clock.instant()));
    }
}
