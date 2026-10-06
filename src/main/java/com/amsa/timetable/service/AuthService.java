package com.amsa.timetable.service;

import com.amsa.timetable.dto.AuthRequest;
import com.amsa.timetable.dto.AuthResponse;
import com.amsa.timetable.dto.RegisterRequest;
import com.amsa.timetable.dto.UserProfileDto;
import com.amsa.timetable.entity.User;
import com.amsa.timetable.repository.UserRepository;
import com.amsa.timetable.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtTokenProvider tokenProvider,
                       AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.auditService = auditService;
    }

    public AuthResponse login(AuthRequest request) {
        return performLogin(request, null);
    }

    public AuthResponse loginHod(AuthRequest request) {
        return performLogin(request, "HOD");
    }

    public AuthResponse loginTeacher(AuthRequest request) {
        return performLogin(request, "TEACHER");
    }

    private AuthResponse performLogin(AuthRequest request, String portalType) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found: " + request.getUsername()));

            boolean isAdminOrHod = "ROLE_SUPER_USER".equalsIgnoreCase(user.getRole()) ||
                                   "ROLE_ADMIN".equalsIgnoreCase(user.getRole()) ||
                                   "ROLE_HOD".equalsIgnoreCase(user.getRole());

            if ("HOD".equals(portalType) && !isAdminOrHod) {
                auditService.log("LOGIN_PORTAL_MISMATCH", "User", user.getId().toString(),
                        "Teacher account " + user.getUsername() + " attempted login at HOD Portal", "DENIED");
                throw new org.springframework.security.access.AccessDeniedException(
                        "Access Denied: This portal is strictly for HOD / Academic Coordinator accounts. Please use the Teacher Login portal.");
            }

            if ("TEACHER".equals(portalType) && isAdminOrHod) {
                auditService.log("LOGIN_PORTAL_MISMATCH", "User", user.getId().toString(),
                        "Admin/HOD account " + user.getUsername() + " attempted login at Teacher Portal", "DENIED");
                throw new org.springframework.security.access.AccessDeniedException(
                        "Access Denied: You have an Administrative / HOD account. Please use the HOD / Academic Coordinator Login portal.");
            }

            String token = tokenProvider.generateToken(user.getUsername(), user.getRole(), user.getId(), user.getFullName());
            auditService.log("LOGIN_SUCCESS", "User", user.getId().toString(), "User logged in successfully: " + user.getUsername() + " via " + (portalType != null ? portalType : "STANDARD") + " portal");

            return new AuthResponse(token, user.getId(), user.getUsername(), user.getFullName(),
                    user.getEmail(), user.getDesignation(), user.getDepartment(), user.getRole());
        } catch (org.springframework.security.access.AccessDeniedException e) {
            throw e;
        } catch (Exception e) {
            auditService.log("LOGIN_FAILURE", "User", null, "Failed login attempt for username: " + request.getUsername(), "FAILURE");
            throw new RuntimeException("Invalid username or password");
        }
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken: " + request.getUsername());
        }

        String role = (request.getRole() != null && request.getRole().equalsIgnoreCase("ROLE_SUPER_USER"))
                ? "ROLE_SUPER_USER" : "ROLE_TEACHER";

        User user = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getEmail(),
                request.getDesignation() != null ? request.getDesignation() : "Assistant Professor",
                request.getDepartment() != null ? request.getDepartment() : "Computer Science",
                role
        );

        User savedUser = userRepository.save(user);
        auditService.log("REGISTER_USER", "User", savedUser.getId().toString(), "New user registered: " + savedUser.getUsername() + " (" + role + ")");

        String token = tokenProvider.generateToken(savedUser.getUsername(), savedUser.getRole(), savedUser.getId(), savedUser.getFullName());
        return new AuthResponse(token, savedUser.getId(), savedUser.getUsername(), savedUser.getFullName(),
                savedUser.getEmail(), savedUser.getDesignation(), savedUser.getDepartment(), savedUser.getRole());
    }

    public UserProfileDto getCurrentUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return new UserProfileDto(user.getId(), user.getUsername(), user.getFullName(),
                user.getEmail(), user.getDesignation(), user.getDepartment(), user.getRole());
    }

    public UserProfileDto updateProfile(String username, UserProfileDto dto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        if (dto.getFullName() != null) user.setFullName(dto.getFullName());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getDesignation() != null) user.setDesignation(dto.getDesignation());
        if (dto.getDepartment() != null) user.setDepartment(dto.getDepartment());

        User updated = userRepository.save(user);
        auditService.log("UPDATE_PROFILE", "User", updated.getId().toString(), "User updated profile: " + updated.getUsername());
        return new UserProfileDto(updated.getId(), updated.getUsername(), updated.getFullName(),
                updated.getEmail(), updated.getDesignation(), updated.getDepartment(), updated.getRole());
    }
}
