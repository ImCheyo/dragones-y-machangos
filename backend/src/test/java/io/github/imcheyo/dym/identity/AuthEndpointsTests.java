package io.github.imcheyo.dym.identity;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import io.github.imcheyo.dym.IntegrationTest;
import jakarta.servlet.http.Cookie;
import java.io.UnsupportedEncodingException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@IntegrationTest
class AuthEndpointsTests {

    private static final String PASSWORD = "correct-horse-battery";
    private static final String REFRESH_COOKIE = "dym_refresh";

    @Autowired
    private MockMvcTester mvc;

    @Test
    void registerReturnsAccessTokenAndRefreshCookie() {
        MvcTestResult result = register(uniqueEmail(), PASSWORD);

        assertThat(result).hasStatus(HttpStatus.CREATED);
        assertThat(result).bodyJson().extractingPath("$.tokenType").isEqualTo("Bearer");
        assertThat(result).cookies()
            .containsCookie(REFRESH_COOKIE)
            .isHttpOnly(REFRESH_COOKIE, true)
            .isSecure(REFRESH_COOKIE, true);
    }

    @Test
    void registerRejectsDuplicateEmailIgnoringCase() {
        String email = uniqueEmail();
        register(email, PASSWORD);

        assertThat(register(email.toUpperCase(), PASSWORD)).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void registerRejectsShortPassword() {
        assertThat(register(uniqueEmail(), "short")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void loginWithValidCredentialsReturnsAccessToken() {
        String email = uniqueEmail();
        register(email, PASSWORD);

        MvcTestResult result = login(email, PASSWORD);

        assertThat(result).hasStatusOk();
        assertThat(result).cookies().containsCookie(REFRESH_COOKIE);
    }

    @Test
    void loginWithWrongPasswordReturnsGenericError() {
        String email = uniqueEmail();
        register(email, PASSWORD);

        MvcTestResult result = login(email, "wrong-password");

        assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo("Email o contraseña incorrectos.");
    }

    @Test
    void meRequiresAuthentication() {
        assertThat(mvc.get().uri("/api/me")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void meReturnsTheAuthenticatedUser() {
        String email = uniqueEmail();
        String accessToken = accessTokenOf(register(email, PASSWORD));

        assertThat(mvc.get().uri("/api/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
            .hasStatusOk()
            .bodyJson().extractingPath("$.email").isEqualTo(email);
    }

    @Test
    void refreshRotatesTheRefreshToken() {
        Cookie original = refreshCookieOf(register(uniqueEmail(), PASSWORD));

        MvcTestResult refreshed = refresh(original);

        assertThat(refreshed).hasStatusOk();
        assertThat(refreshCookieOf(refreshed).getValue()).isNotEqualTo(original.getValue());
    }

    @Test
    void reusingARefreshTokenRevokesAllSessions() {
        Cookie original = refreshCookieOf(register(uniqueEmail(), PASSWORD));
        Cookie rotated = refreshCookieOf(refresh(original));

        assertThat(refresh(original)).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(refresh(rotated)).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void logoutRevokesTheRefreshToken() {
        Cookie cookie = refreshCookieOf(register(uniqueEmail(), PASSWORD));

        assertThat(mvc.post().uri("/api/auth/logout").cookie(cookie)).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(refresh(cookie)).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    private MvcTestResult register(String email, String password) {
        return mvc.post().uri("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                        {"email": "%s", "displayName": "Suspiro", "password": "%s"}
                        """.formatted(email, password))
            .exchange();
    }

    private MvcTestResult login(String email, String password) {
        return mvc.post().uri("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                        {"email": "%s", "password": "%s"}
                        """.formatted(email, password))
            .exchange();
    }

    private MvcTestResult refresh(Cookie cookie) {
        return mvc.post().uri("/api/auth/refresh").cookie(cookie).exchange();
    }

    private static String accessTokenOf(MvcTestResult result) {
        return JsonPath.read(contentOf(result), "$.accessToken");
    }

    private static Cookie refreshCookieOf(MvcTestResult result) {
        Cookie cookie = result.getResponse().getCookie(REFRESH_COOKIE);
        assertThat(cookie).as("refresh cookie").isNotNull();
        return cookie;
    }

    private static String contentOf(MvcTestResult result) {
        try {
            return result.getResponse().getContentAsString();
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }
}
