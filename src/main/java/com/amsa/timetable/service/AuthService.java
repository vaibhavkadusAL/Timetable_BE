package com.amsa.timetable.service;

import com.amsa.timetable.dto.AuthRequest;
import com.amsa.timetable.dto.AuthResponse;
import com.amsa.timetable.dto.ChangePasswordRequest;
import com.amsa.timetable.dto.RegisterRequest;
import com.amsa.timetable.dto.UserProfileDto;
import com.amsa.timetable.entity.RefreshToken;
import com.amsa.timetable.entity.User;
import com.amsa.timetable.repository.RefreshTokenRepository;
import com.amsa.timetable.repository.UserRepository;
import com.amsa.timetable.security.JwtTokenProvider;
import com.amsa.timetable.security.LoginAttemptService;
import com.amsa.timetable.security.PasswordPolicyValidator;
import com.amsa.timetable.security.TokenRevocationService;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Set<String> ALLOWED_ROLES = Set.of("ROLE_TEACHER", "ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD");

    public static final class LoginResult {
        private final AuthResponse authResponse;
        private final String rawRefreshToken;

        public LoginResult(AuthResponse authResponse, String rawRefreshToken) {
            this.authResponse = authResponse;
            this.rawRefreshToken = rawRefreshToken;
        }

        public AuthResponse getAuthResponse() { return authResponse; }
        public String getRawRefreshToken() { return rawRefreshToken; }
    }

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final AuditService auditService;
    private final LoginAttemptService loginAttemptService;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final TokenRevocationService tokenRevocationService;

    @Value("${app.jwt.refresh-expiration-ms:604800000}")
    private long refreshExpirationMs;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider tokenProvider,
            AuditService auditService,
            LoginAttemptService loginAttemptService,
            PasswordPolicyValidator passwordPolicyValidator,
            TokenRevocationService tokenRevocationService) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.auditService = auditService;
        this.loginAttemptService = loginAttemptService;
        this.passwordPolicyValidator = passwordPolicyValidator;
        this.tokenRevocationService = tokenRevocationService;
    }

    public AuthResponse login(AuthRequest request) {
        return loginWithSession(request, "local").getAuthResponse();
    }

    public AuthResponse loginHod(AuthRequest request) {
        return loginHodWithSession(request, "local").getAuthResponse();
    }

    public AuthResponse loginTeacher(AuthRequest request) {
        return loginTeacherWithSession(request, "local").getAuthResponse();
    }

    @Transactional
    public LoginResult loginWithSession(AuthRequest request, String clientIp) {
        return performLogin(request, null, clientIp);
    }

    @Transactional
    public LoginResult loginHodWithSession(AuthRequest request, String clientIp) {
        return performLogin(request, "HOD", clientIp);
    }

    @Transactional
    public LoginResult loginTeacherWithSession(AuthRequest request, String clientIp) {
        return performLogin(request, "TEACHER", clientIp);
    }

    private LoginResult performLogin(AuthRequest request, String portalType, String clientIp) {
        String username = request.getUsername() != null ? request.getUsername().trim() : "";
        if (loginAttemptService.isBlocked(username, clientIp)) {
            log.warn("Blocked login due to repeated failures [username={}, portal={}]", sanitize(username), portalType);
            auditService.log("LOGIN_RATE_LIMITED", "User", null, "Temporary lockout active for username: " + sanitize(username), "DENIED");
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too many failed login attempts. Please try again in a few minutes.");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password."));

            if (!user.isActive()) {
                throw new AccessDeniedException("This account has been deactivated.");
            }

            boolean isAdminOrHod = isAdminRole(user.getRole());

            if ("HOD".equals(portalType) && !isAdminOrHod) {
                auditService.log("LOGIN_PORTAL_MISMATCH", "User", user.getId().toString(),
                        "Teacher account attempted login at HOD Portal: " + user.getUsername(), "DENIED");
                throw new AccessDeniedException(
                        "Access Denied: This portal is strictly for HOD / Academic Coordinator accounts. Please use the Teacher Login portal.");
            }

            if ("TEACHER".equals(portalType) && isAdminOrHod) {
                auditService.log("LOGIN_PORTAL_MISMATCH", "User", user.getId().toString(),
                        "Admin/HOD account attempted login at Teacher Portal: " + user.getUsername(), "DENIED");
                throw new AccessDeniedException(
                        "Access Denied: You have an Administrative / HOD account. Please use the HOD / Academic Coordinator Login portal.");
            }

            loginAttemptService.recordSuccess(username, clientIp);
            String token = tokenProvider.generateToken(user.getUsername(), user.getRole(), user.getId(), user.getFullName());
            String rawRefresh = createRefreshToken(user.getId(), UUID.randomUUID().toString());
            auditService.log("LOGIN_SUCCESS", "User", user.getId().toString(),
                    "User logged in via " + (portalType != null ? portalType : "STANDARD") + " portal");

            AuthResponse authResponse = new AuthResponse(token, user.getId(), user.getUsername(), user.getFullName(),
                    user.getEmail(), user.getDesignation(), user.getDepartment(), user.getRole());
            return new LoginResult(authResponse, rawRefresh);
        } catch (AccessDeniedException | ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            int failures = loginAttemptService.recordFailure(username, clientIp);
            log.warn("Failed authentication attempt [username={}, failures={}, portal={}]", sanitize(username), failures, portalType);
            auditService.log("LOGIN_FAILURE", "User", null, "Failed login attempt #" + failures + " for user: " + sanitize(username), "FAILURE");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
        }
    }

    @Transactional(noRollbackFor = {ResponseStatusException.class})
    public LoginResult refreshAccessToken(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token missing.");
        }
        String hash = sha256Hex(rawRefreshToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token."));

        if (existing.isRevoked()) {
            // Replay / reuse detected -> revoke entire token family
            List<RefreshToken> familyTokens = refreshTokenRepository.findByTokenFamily(existing.getTokenFamily());
            familyTokens.forEach(t -> t.setRevoked(true));
            refreshTokenRepository.saveAll(familyTokens);
            tokenRevocationService.revokeAllForUser(existing.getUserId());
            log.warn("Refresh token reuse detected; revoked session family [userId={}]", existing.getUserId());
            auditService.log("REFRESH_TOKEN_REUSE", "User", existing.getUserId().toString(), "Revoked session family after token replay", "DENIED");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired. Please sign in again.");
        }

        if (existing.getExpiresAt().isBefore(Instant.now())) {
            existing.setRevoked(true);
            refreshTokenRepository.save(existing);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expired. Please sign in again.");
        }

        User user = userRepository.findById(existing.getUserId())
                .filter(User::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User account unavailable."));

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        String newAccessToken = tokenProvider.generateToken(user.getUsername(), user.getRole(), user.getId(), user.getFullName());
        String newRefreshRaw = createRefreshToken(user.getId(), existing.getTokenFamily());
        AuthResponse response = new AuthResponse(newAccessToken, user.getId(), user.getUsername(), user.getFullName(),
                user.getEmail(), user.getDesignation(), user.getDepartment(), user.getRole());
        return new LoginResult(response, newRefreshRaw);
    }

    @Transactional
    public void logout(String rawAccessToken, String rawRefreshToken) {
        if (rawAccessToken != null && !rawAccessToken.isBlank()) {
            try {
                Claims claims = tokenProvider.parseClaims(rawAccessToken);
                long expMs = claims.getExpiration() != null ? claims.getExpiration().getTime() : System.currentTimeMillis();
                tokenRevocationService.revokeToken(claims.getId(), expMs);
                auditService.log("LOGOUT", "User", claims.get("userId") != null ? claims.get("userId").toString() : null, "User signed out");
            } catch (Exception ignored) {
                // Token already invalid/expired
            }
        }
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokenRepository.findByTokenHash(sha256Hex(rawRefreshToken)).ifPresent(rt -> {
                List<RefreshToken> familyTokens = refreshTokenRepository.findByTokenFamily(rt.getTokenFamily());
                familyTokens.forEach(t -> t.setRevoked(true));
                refreshTokenRepository.saveAll(familyTokens);
            });
        }
        SecurityContextHolder.clearContext();
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username is already registered.");
        }

        passwordPolicyValidator.validateOrThrow(request.getPassword(), request.getUsername());

        String requestedRole = request.getRole() != null ? request.getRole().trim().toUpperCase() : "ROLE_TEACHER";
        if (!ALLOWED_ROLES.contains(requestedRole)) {
            requestedRole = "ROLE_TEACHER";
        }

        User user = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getEmail(),
                request.getDesignation() != null ? request.getDesignation() : "Assistant Professor",
                request.getDepartment() != null ? request.getDepartment() : "Computer Science",
                requestedRole
        );

        User savedUser = userRepository.save(user);
        auditService.log("REGISTER_USER", "User", savedUser.getId().toString(),
                "Admin registered user: " + savedUser.getUsername() + " (" + requestedRole + ")");

        return new AuthResponse(null, savedUser.getId(), savedUser.getUsername(), savedUser.getFullName(),
                savedUser.getEmail(), savedUser.getDesignation(), savedUser.getDepartment(), savedUser.getRole());
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            auditService.log("PASSWORD_CHANGE_FAILED", "User", user.getId().toString(), "Incorrect current password provided", "FAILURE");
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new IllegalArgumentException("New password must differ from current password.");
        }

        passwordPolicyValidator.validateOrThrow(request.getNewPassword(), user.getUsername());
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all previously issued tokens for this user
        tokenRevocationService.revokeAllForUser(user.getId());
        List<RefreshToken> tokens = refreshTokenRepository.findByUserId(user.getId());
        tokens.forEach(t -> t.setRevoked(true));
        refreshTokenRepository.saveAll(tokens);

        auditService.log("PASSWORD_CHANGED", "User", user.getId().toString(), "User rotated password successfully");
    }

    public UserProfileDto getCurrentUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
        return toDto(user);
    }

    @Transactional
    public UserProfileDto updateProfile(String username, UserProfileDto dto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        if (dto.getFullName() != null && !dto.getFullName().isBlank()) user.setFullName(dto.getFullName().trim());
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) user.setEmail(dto.getEmail().trim());
        if (dto.getDesignation() != null && !dto.getDesignation().isBlank()) user.setDesignation(dto.getDesignation().trim());
        if (dto.getDepartment() != null && !dto.getDepartment().isBlank()) user.setDepartment(dto.getDepartment().trim());

        User updated = userRepository.save(user);
        auditService.log("UPDATE_PROFILE", "User", updated.getId().toString(), "User updated own profile");
        return toDto(updated);
    }

    private String createRefreshToken(Long userId, String family) {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        String hash = sha256Hex(raw);
        RefreshToken rt = new RefreshToken(hash, family, userId, Instant.now().plusMillis(refreshExpirationMs));
        refreshTokenRepository.save(rt);
        return raw;
    }

    private static UserProfileDto toDto(User user) {
        return new UserProfileDto(user.getId(), user.getUsername(), user.getFullName(),
                user.getEmail(), user.getDesignation(), user.getDepartment(), user.getRole());
    }

    private static boolean isAdminRole(String role) {
        return "ROLE_SUPER_USER".equalsIgnoreCase(role) ||
               "ROLE_ADMIN".equalsIgnoreCase(role) ||
               "ROLE_HOD".equalsIgnoreCase(role);
    }

    private static String sha256Hex(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private static String sanitize(String s) {
        return s == null ? "" : s.replaceAll("[\\r\\n\\t\\p{Cntrl}]", "_");
    }
}
