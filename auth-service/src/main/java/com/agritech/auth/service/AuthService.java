package com.agritech.auth.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agritech.auth.config.JwtService;
import com.agritech.auth.dto.AuthResponse;
import com.agritech.auth.dto.LoginRequest;
import com.agritech.auth.dto.RegisterRequest;
import com.agritech.auth.dto.RegisterResponse;
import com.agritech.auth.dto.ResendOtpRequest;
import com.agritech.auth.dto.TokenValidationResponse;
import com.agritech.auth.dto.UserProfileResponse;
import com.agritech.auth.dto.VerificationStatusResponse;
import com.agritech.auth.dto.VerifyEmailRequest;
import com.agritech.auth.entity.Role;
import com.agritech.auth.entity.User;
import com.agritech.auth.exception.AccountNotVerifiedException;
import com.agritech.auth.exception.DuplicateResourceException;
import com.agritech.auth.exception.InvalidCredentialsException;
import com.agritech.auth.exception.InvalidOtpException;
import com.agritech.auth.exception.ResourceNotFoundException;
import com.agritech.auth.repository.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int OTP_EXPIRY_MINUTES = 10;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final boolean exposeOtpInResponse;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailService emailService,
            @Value("${agritech.auth.expose-otp-in-response:true}") boolean exposeOtpInResponse) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
        this.exposeOtpInResponse = exposeOtpInResponse;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with email '" + normalizedEmail + "' already exists.");
        }

        String otp = generateSixDigitOtp();
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES);

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setFarmName(request.getFarmName());
        user.setLocation(request.getLocation());
        user.setRole(request.getRole() != null ? request.getRole() : Role.FARMER);
        user.setVerified(false);
        user.setOtpCode(otp);
        user.setOtpExpiry(expiry);

        User saved = userRepository.save(user);
        boolean mailSent = emailService.sendOtpEmail(saved.getEmail(), saved.getFullName(), otp);
        log.info("Registered user {} (id={}). Email dispatched via SMTP: {}", saved.getEmail(), saved.getId(), mailSent);

        String message = mailSent
                ? "Registration successful. A 6-digit verification OTP has been emailed to " + saved.getEmail()
                : "Registration successful. SMTP not configured; check logs or otpCode field for verification OTP.";

        return new RegisterResponse(
                saved.getId(),
                saved.getFullName(),
                saved.getEmail(),
                saved.isVerified(),
                exposeOtpInResponse ? otp : null,
                expiry,
                message);
    }

    @Transactional
    public VerificationStatusResponse verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email: " + request.getEmail()));

        if (user.isVerified()) {
            return new VerificationStatusResponse(user.getEmail(), true, "Email is already verified.");
        }

        if (user.getOtpCode() == null || user.getOtpExpiry() == null) {
            throw new InvalidOtpException("No active OTP found. Please request a new OTP.");
        }

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new InvalidOtpException("OTP has expired. Please request a new OTP.");
        }

        if (!user.getOtpCode().equals(request.getOtp().trim())) {
            throw new InvalidOtpException("Invalid 6-digit OTP code.");
        }

        user.setVerified(true);
        user.setOtpCode(null);
        user.setOtpExpiry(null);
        userRepository.save(user);

        log.info("User {} verified successfully.", user.getEmail());
        return new VerificationStatusResponse(user.getEmail(), true, "Email verified successfully. You may now log in.");
    }

    @Transactional
    public RegisterResponse resendOtp(ResendOtpRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email: " + request.getEmail()));

        if (user.isVerified()) {
            return new RegisterResponse(user.getId(), user.getFullName(), user.getEmail(), true,
                    null, null, "Account is already verified.");
        }

        String otp = generateSixDigitOtp();
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES);
        user.setOtpCode(otp);
        user.setOtpExpiry(expiry);
        userRepository.save(user);

        boolean mailSent = emailService.sendOtpEmail(user.getEmail(), user.getFullName(), otp);
        String msg = mailSent ? "A new 6-digit OTP has been sent to " + user.getEmail()
                : "New OTP generated (SMTP not configured; check logs or otpCode).";

        return new RegisterResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                false,
                exposeOtpInResponse ? otp : null,
                expiry,
                msg);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        if (!user.isVerified()) {
            throw new AccountNotVerifiedException(
                    "Account email is not verified. Please verify your 6-digit OTP before logging in.");
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getFarmName(),
                user.isVerified(),
                "Login successful.");
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfileById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer/User not found with id: " + id));
        return toProfile(user);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfileByEmail(String email) {
        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return toProfile(user);
    }

    public TokenValidationResponse validateToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return new TokenValidationResponse(false, null, null, null, null);
        }
        String token = rawToken.startsWith("Bearer ") ? rawToken.substring(7).trim() : rawToken.trim();
        try {
            Claims claims = jwtService.parseToken(token);
            Long userId = claims.get("userId", Number.class) != null
                    ? claims.get("userId", Number.class).longValue()
                    : null;
            return new TokenValidationResponse(
                    true,
                    userId,
                    claims.getSubject(),
                    claims.get("name", String.class),
                    claims.get("role", String.class));
        } catch (JwtException | IllegalArgumentException ex) {
            return new TokenValidationResponse(false, null, null, null, null);
        }
    }

    private UserProfileResponse toProfile(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getFarmName(),
                user.getLocation(),
                user.getRole(),
                user.isVerified());
    }

    private String generateSixDigitOtp() {
        int code = 100000 + SECURE_RANDOM.nextInt(900000);
        return String.valueOf(code);
    }
}
