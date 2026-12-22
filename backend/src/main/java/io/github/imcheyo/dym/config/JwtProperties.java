package io.github.imcheyo.dym.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("dym.security.jwt")
public record JwtProperties(String secret, String issuer, Duration accessTokenTtl) {
}
