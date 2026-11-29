package com.psychplatform.auth;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Typed binding for the "jwt.*" settings in application.yml.
 *
 * @param secret HMAC key, at least 32 bytes for HS256. Comes from the JWT_SECRET env var outside dev.
 * @param ttl    how long an access token stays valid
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, Duration ttl) {

    public JwtProperties {
        if (secret == null || secret.getBytes().length < 32) {
            throw new IllegalArgumentException("jwt.secret must be at least 32 bytes long");
        }
        if (ttl == null) {
            ttl = Duration.ofHours(1);
        }
    }
}
