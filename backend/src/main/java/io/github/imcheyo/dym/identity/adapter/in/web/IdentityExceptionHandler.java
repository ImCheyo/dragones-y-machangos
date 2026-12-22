package io.github.imcheyo.dym.identity.adapter.in.web;

import io.github.imcheyo.dym.identity.domain.EmailAlreadyRegisteredException;
import io.github.imcheyo.dym.identity.domain.InvalidCredentialsException;
import io.github.imcheyo.dym.identity.domain.InvalidRefreshTokenException;
import io.github.imcheyo.dym.identity.domain.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = IdentityExceptionHandler.class)
class IdentityExceptionHandler {

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    ProblemDetail emailAlreadyRegistered() {
        return problem(HttpStatus.CONFLICT, "Email ya registrado", "Ya existe una cuenta con ese email.");
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ProblemDetail invalidCredentials() {
        return problem(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas", "Email o contraseña incorrectos.");
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    ProblemDetail invalidRefreshToken() {
        return problem(HttpStatus.UNAUTHORIZED, "Sesión caducada", "Tu sesión ha caducado. Vuelve a iniciar sesión.");
    }

    @ExceptionHandler(UserNotFoundException.class)
    ProblemDetail userNotFound() {
        return problem(HttpStatus.NOT_FOUND, "Usuario no encontrado", "El usuario ya no existe.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail invalidData(IllegalArgumentException e) {
        return problem(HttpStatus.BAD_REQUEST, "Datos no válidos", e.getMessage());
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
