package com.amsa.timetable.security;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class SecurityStartupValidator {

    private static final Logger log = LoggerFactory.getLogger(SecurityStartupValidator.class);
    private static final String COMPROMISED_DEFAULT_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    @Value("${app.env:production}")
    private String appEnv;

    @Value("${app.jwt.secret:}")
    private String jwtSecret;

    @Value("${app.cors.allowed-origins:}")
    private String allowedOrigins;

    @PostConstruct
    public void validateConfiguration() {
        boolean isTest = "test".equalsIgnoreCase(appEnv);
        boolean isProduction = "production".equalsIgnoreCase(appEnv) || "prod".equalsIgnoreCase(appEnv);

        if (jwtSecret == null || jwtSecret.isBlank() || jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET must be configured with at least 32 bytes (256 bits) of high-entropy key material.");
        }

        if (COMPROMISED_DEFAULT_SECRET.equals(jwtSecret) && !isTest) {
            throw new IllegalStateException("Default/publicly exposed JWT_SECRET must not be used. Configure a unique secret in JWT_SECRET.");
        }

        if (isProduction) {
            if (allowedOrigins == null || allowedOrigins.isBlank() || allowedOrigins.contains("*")) {
                throw new IllegalStateException("Production requires explicit CORS_ALLOWED_ORIGINS without wildcard '*'.");
            }
        } else if (!isTest) {
            log.info("SecurityStartupValidator active [env={}]", appEnv);
        }
    }
}
