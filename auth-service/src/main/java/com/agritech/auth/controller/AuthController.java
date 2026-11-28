package com.agritech.auth.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.agritech.auth.dto.AuthResponse;
import com.agritech.auth.dto.LoginRequest;
import com.agritech.auth.dto.RegisterRequest;
import com.agritech.auth.dto.RegisterResponse;
import com.agritech.auth.dto.ResendOtpRequest;
import com.agritech.auth.dto.TokenValidationResponse;
import com.agritech.auth.dto.UserProfileResponse;
import com.agritech.auth.dto.VerificationStatusResponse;
import com.agritech.auth.dto.VerifyEmailRequest;
import com.agritech.auth.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<VerificationStatusResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return ResponseEntity.ok(authService.verifyEmail(request));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<RegisterResponse> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        return ResponseEntity.ok(authService.resendOtp(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validate(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
            @RequestParam(value = "token", required = false) String tokenParam) {
        String raw = (authHeader != null && !authHeader.isBlank()) ? authHeader : tokenParam;
        return ResponseEntity.ok(authService.validateToken(raw));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserProfileResponse> getUserById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(authService.getUserProfileById(id));
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(value = "email", required = false) String email) {
        if (headerUserId != null) {
            return ResponseEntity.ok(authService.getUserProfileById(headerUserId));
        }
        if (email != null && !email.isBlank()) {
            return ResponseEntity.ok(authService.getUserProfileByEmail(email));
        }
        throw new IllegalArgumentException("Either X-User-Id header or email query parameter is required.");
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "auth-service", "status", "UP"));
    }
}
