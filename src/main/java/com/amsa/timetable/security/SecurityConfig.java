package com.amsa.timetable.security;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RateLimitingFilter rateLimitingFilter;

    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    @Value("${app.env:production}")
    private String appEnv;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, RateLimitingFilter rateLimitingFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.rateLimitingFilter = rateLimitingFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.deny())
                .contentTypeOptions(Customizer.withDefaults())
                .cacheControl(Customizer.withDefaults())
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .httpStrictTransportSecurity(hsts -> hsts
                    .includeSubDomains(true)
                    .maxAgeInSeconds(31536000)
                )
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'none'; frame-ancestors 'none'; base-uri 'none'; form-action 'none'"
                ))
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, authException) -> {
                    log.warn("Unauthorized request [method={}, path={}]", request.getMethod(), sanitizePath(request.getRequestURI()));
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.getWriter().write("{\"status\":401,\"error\":\"UNAUTHORIZED\",\"message\":\"Authentication required.\"}");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    log.warn("Access denied [method={}, path={}]", request.getMethod(), sanitizePath(request.getRequestURI()));
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.getWriter().write("{\"status\":403,\"error\":\"FORBIDDEN\",\"message\":\"Insufficient permissions.\"}");
                })
            )
            .authorizeHttpRequests(auth -> auth
                // Public Authentication endpoints (login, refresh, logout only)
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/login/hod", "/api/auth/login/teacher", "/api/auth/refresh", "/api/auth/logout").permitAll()
                .requestMatchers("/api/auth/me", "/api/auth/change-password").authenticated()
                .requestMatchers("/api/auth/register").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")

                // Strictly read-only Public Student Timetable & health check
                .requestMatchers(HttpMethod.GET, "/api/public/**").permitAll()

                // Public & Authenticated Chatbot Query & Feedback (strictly input-sanitized & rate-limited)
                .requestMatchers(HttpMethod.POST, "/api/chatbot/query", "/api/chatbot/feedback").permitAll()

                // Teacher Owner Self-Service endpoints
                .requestMatchers("/api/teacher/me/**").hasAnyAuthority("ROLE_TEACHER", "ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")

                // Notification endpoints (ownership checked per notification ID in service)
                .requestMatchers("/api/notifications/**").authenticated()

                // Admin / HOD Master & System Operations
                .requestMatchers("/api/academic/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/reports/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/analytics/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/backup/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/master/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/faculty/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/csv/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/audit/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/timetable/generate", "/api/timetable/publish", "/api/timetable/reset", "/api/timetable/adjust")
                    .hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/chatbot/test-suite", "/api/chatbot/training-metrics", "/api/chatbot/feedback", "/api/chatbot/feedback/*/approve")
                    .hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")

                // Authenticated Timetable read (controller/service enforces teacher IDOR boundaries)
                .requestMatchers(HttpMethod.GET, "/api/timetable/**").authenticated()

                // Block H2 console and any unrecognized paths
                .requestMatchers("/h2-console/**").denyAll()
                .anyRequest().authenticated()
            );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(rateLimitingFilter, JwtAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .map(s -> s.endsWith("/") ? s.substring(0, s.length() - 1) : s)
                .filter(s -> !s.isEmpty() && !s.equals("*"))
                .toList();

        if (origins.isEmpty()) {
            if ("production".equalsIgnoreCase(appEnv) || "prod".equalsIgnoreCase(appEnv)) {
                throw new IllegalStateException("Explicit non-wildcard CORS_ALLOWED_ORIGINS must be configured in production.");
            }
            configuration.setAllowedOrigins(List.of("http://localhost:5173", "http://127.0.0.1:5173"));
        } else {
            configuration.setAllowedOrigins(origins);
        }

        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin"));
        configuration.setExposedHeaders(List.of("Content-Disposition"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    private static String sanitizePath(String path) {
        return path == null ? "" : path.replaceAll("[\\r\\n\\t]", "_");
    }
}
