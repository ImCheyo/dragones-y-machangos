package io.github.imcheyo.dym.identity.domain;

public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException() {
        super("invalid refresh token");
    }
}
