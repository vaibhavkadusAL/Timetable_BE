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
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String token = tokenProvider.generateToken(user.getUsername(), user.getRole(), user.getId(), user.getFullName());
            auditService.log("LOGIN_SUCCESS", "User", user.getId().toString(), "User logged in successfully: " + user.getUsername());

            return new AuthResponse(token, user.getId(), user.getUsername(), user.getFullName(),
                    user.getEmail(), user.getDesignation(), user.getDepartment(), user.getRole());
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
