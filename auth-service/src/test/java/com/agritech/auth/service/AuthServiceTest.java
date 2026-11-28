package com.agritech.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.agritech.auth.config.JwtService;
import com.agritech.auth.dto.AuthResponse;
import com.agritech.auth.dto.LoginRequest;
import com.agritech.auth.dto.RegisterRequest;
import com.agritech.auth.dto.RegisterResponse;
import com.agritech.auth.dto.VerificationStatusResponse;
import com.agritech.auth.dto.VerifyEmailRequest;
import com.agritech.auth.entity.Role;
import com.agritech.auth.entity.User;
import com.agritech.auth.exception.AccountNotVerifiedException;
import com.agritech.auth.exception.InvalidOtpException;
import com.agritech.auth.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService("AgriTechSuperSecretKeyForJwtSigning2025MustBeAtLeast32Chars!", 3600000);
        authService = new AuthService(userRepository, passwordEncoder, jwtService, emailService, true);
    }

    @Test
    void registerGeneratesOtpAndDispatchesEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Suresh Patil");
        req.setEmail("suresh@farm.com");
        req.setPassword("Secret123");
        req.setFarmName("Patil Agro");

        when(userRepository.existsByEmailIgnoreCase("suresh@farm.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });
        when(emailService.sendOtpEmail(anyString(), anyString(), anyString())).thenReturn(true);

        RegisterResponse res = authService.register(req);

        assertEquals(10L, res.getUserId());
        assertNotNull(res.getOtpCode());
        assertEquals(6, res.getOtpCode().length());
        verify(emailService).sendOtpEmail("suresh@farm.com", "Suresh Patil", res.getOtpCode());
    }

    @Test
    void loginRejectsUnverifiedAccount() {
        User unverified = new User();
        unverified.setId(1L);
        unverified.setEmail("unverified@farm.com");
        unverified.setPassword(passwordEncoder.encode("Secret123"));
        unverified.setVerified(false);
        unverified.setRole(Role.FARMER);

        when(userRepository.findByEmailIgnoreCase("unverified@farm.com")).thenReturn(Optional.of(unverified));

        LoginRequest req = new LoginRequest();
        req.setEmail("unverified@farm.com");
        req.setPassword("Secret123");

        assertThrows(AccountNotVerifiedException.class, () -> authService.login(req));
    }

    @Test
    void verifyEmailAndLoginSucceedsWithValidOtp() {
        User user = new User();
        user.setId(2L);
        user.setFullName("Kiran Rao");
        user.setEmail("kiran@farm.com");
        user.setPassword(passwordEncoder.encode("Secret123"));
        user.setRole(Role.FARMER);
        user.setVerified(false);
        user.setOtpCode("654321");
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));

        when(userRepository.findByEmailIgnoreCase("kiran@farm.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        VerifyEmailRequest verifyReq = new VerifyEmailRequest();
        verifyReq.setEmail("kiran@farm.com");
        verifyReq.setOtp("654321");

        VerificationStatusResponse status = authService.verifyEmail(verifyReq);
        assertTrue(status.isVerified());

        LoginRequest loginReq = new LoginRequest();
        loginReq.setEmail("kiran@farm.com");
        loginReq.setPassword("Secret123");

        AuthResponse auth = authService.login(loginReq);
        assertNotNull(auth.getToken());
        assertEquals("kiran@farm.com", auth.getEmail());
    }

    @Test
    void verifyEmailRejectsWrongOtp() {
        User user = new User();
        user.setEmail("kiran@farm.com");
        user.setVerified(false);
        user.setOtpCode("654321");
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));

        when(userRepository.findByEmailIgnoreCase("kiran@farm.com")).thenReturn(Optional.of(user));

        VerifyEmailRequest verifyReq = new VerifyEmailRequest();
        verifyReq.setEmail("kiran@farm.com");
        verifyReq.setOtp("111111");

        assertThrows(InvalidOtpException.class, () -> authService.verifyEmail(verifyReq));
    }
}
