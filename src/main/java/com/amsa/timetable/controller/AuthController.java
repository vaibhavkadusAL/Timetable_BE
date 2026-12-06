package com.amsa.timetable.controller;

import com.amsa.timetable.dto.AuthRequest;
import com.amsa.timetable.dto.AuthResponse;
import com.amsa.timetable.dto.ChangePasswordRequest;
import com.amsa.timetable.dto.RegisterRequest;
import com.amsa.timetable.dto.UserProfileDto;
import com.amsa.timetable.security.JwtAuthenticationFilter;
import com.amsa.timetable.security.RateLimitingFilter;
import com.amsa.timetable.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String REFRESH_COOKIE_NAME = "amsa_refresh_token";

    private final AuthService authService;

    @Value("${app.jwt.refresh-expiration-ms:604800000}")
    private long refreshExpirationMs;

    @Value("${app.jwt.cookie-secure:true}")
    private boolean cookieSecure;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request, HttpServletRequest httpRequest) {
        AuthService.LoginResult result = authService.loginWithSession(request, RateLimitingFilter.extractClientIp(httpRequest));
        return withRefreshCookie(result.getAuthResponse(), result.getRawRefreshToken());
    }

    @PostMapping("/login/hod")
    public ResponseEntity<AuthResponse> loginHod(@Valid @RequestBody AuthRequest request, HttpServletRequest httpRequest) {
        AuthService.LoginResult result = authService.loginHodWithSession(request, RateLimitingFilter.extractClientIp(httpRequest));
        return withRefreshCookie(result.getAuthResponse(), result.getRawRefreshToken());
    }

    @PostMapping("/login/teacher")
    public ResponseEntity<AuthResponse> loginTeacher(@Valid @RequestBody AuthRequest request, HttpServletRequest httpRequest) {
        AuthService.LoginResult result = authService.loginTeacherWithSession(request, RateLimitingFilter.extractClientIp(httpRequest));
        return withRefreshCookie(result.getAuthResponse(), result.getRawRefreshToken());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(HttpServletRequest httpRequest) {
        String rawRefresh = extractRefreshCookie(httpRequest);
        AuthService.LoginResult result = authService.refreshAccessToken(rawRefresh);
        return withRefreshCookie(result.getAuthResponse(), result.getRawRefreshToken());
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest httpRequest) {
        String rawAccess = JwtAuthenticationFilter.getJwtFromRequest(httpRequest);
        String rawRefresh = extractRefreshCookie(httpRequest);
        authService.logout(rawAccess, rawRefresh);

        ResponseCookie cleared = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSecure ? "None" : "Lax")
                .path("/api/auth")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .body(Map.of("message", "Signed out securely."));
    }

    @PostMapping("/register")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_USER', 'ROLE_ADMIN', 'ROLE_HOD')")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> changePassword(
            Authentication auth,
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(auth.getName(), request);
        return ResponseEntity.ok(Map.of("message", "Password updated. Please sign in again with your new password."));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> getProfile(Authentication auth) {
        return ResponseEntity.ok(authService.getCurrentUserProfile(auth.getName()));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto> updateProfile(
            Authentication auth,
            @Valid @RequestBody UserProfileDto dto) {
        return ResponseEntity.ok(authService.updateProfile(auth.getName(), dto));
    }

    private ResponseEntity<AuthResponse> withRefreshCookie(AuthResponse body, String rawRefreshToken) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, rawRefreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSecure ? "None" : "Lax")
                .path("/api/auth")
                .maxAge(Duration.ofMillis(refreshExpirationMs))
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(body);
    }

    private static String extractRefreshCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) {
            if (REFRESH_COOKIE_NAME.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
