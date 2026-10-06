package com.amsa.timetable.controller;

import com.amsa.timetable.dto.AuthRequest;
import com.amsa.timetable.dto.AuthResponse;
import com.amsa.timetable.dto.RegisterRequest;
import com.amsa.timetable.dto.UserProfileDto;
import com.amsa.timetable.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/login/hod")
    public ResponseEntity<AuthResponse> loginHod(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.loginHod(request));
    }

    @PostMapping("/login/teacher")
    public ResponseEntity<AuthResponse> loginTeacher(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.loginTeacher(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> getProfile(Authentication auth) {
        return ResponseEntity.ok(authService.getCurrentUserProfile(auth.getName()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileDto> updateProfile(Authentication auth, @RequestBody UserProfileDto dto) {
        return ResponseEntity.ok(authService.updateProfile(auth.getName(), dto));
    }
}
