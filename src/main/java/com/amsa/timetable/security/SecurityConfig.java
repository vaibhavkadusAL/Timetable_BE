package com.amsa.timetable.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Value("${app.cors.allowed-origins:*}")
    private String allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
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
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable())) // For H2 console
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/api/chatbot/test-suite").permitAll()
                .requestMatchers("/api/analytics/**").permitAll()

                // Teacher Owner endpoints
                .requestMatchers("/api/teacher/me/**").hasAnyAuthority("ROLE_TEACHER", "ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")

                // Notification endpoints
                .requestMatchers("/api/notifications/**").authenticated()

                // Admin / HOD Master Operations
                .requestMatchers("/api/academic/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/reports/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/backup/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/master/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/faculty/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/timetable/generate").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/timetable/publish").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/timetable/reset").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/timetable/adjust").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/csv/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/audit/**").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")
                .requestMatchers("/api/chatbot/training-metrics", "/api/chatbot/feedback/*/approve").hasAnyAuthority("ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD")

                // Chatbot query & feedback accessible to all users (authenticated & public)
                .requestMatchers("/api/chatbot/query", "/api/chatbot/feedback").permitAll()

                // Authenticated general read
                .requestMatchers(HttpMethod.GET, "/api/timetable/**").authenticated()

                .anyRequest().authenticated()
            );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        if ("*".equals(allowedOrigins.trim())) {
            configuration.setAllowedOriginPatterns(List.of("*"));
        } else {
            List<String> patterns = Arrays.stream(allowedOrigins.split(","))
                    .map(String::trim)
                    .map(s -> s.endsWith("/") ? s.substring(0, s.length() - 1) : s)
                    .filter(s -> !s.isEmpty())
                    .toList();
            configuration.setAllowedOriginPatterns(patterns.isEmpty() ? List.of("*") : patterns);
        }
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin"));
        configuration.setExposedHeaders(List.of("Authorization", "Content-Disposition"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
