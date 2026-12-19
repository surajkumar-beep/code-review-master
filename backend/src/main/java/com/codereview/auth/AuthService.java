package com.codereview.auth;

import com.codereview.auth.dto.AuthResponse;
import com.codereview.auth.dto.ForgotPasswordRequest;
import com.codereview.auth.dto.LoginRequest;
import com.codereview.auth.dto.RegisterRequest;
import com.codereview.auth.dto.ResetPasswordRequest;
import com.codereview.auth.dto.VerifyOtpRequest;
import com.codereview.common.exception.BusinessException;
import com.codereview.notification.EmailService;
import com.codereview.security.JwtService;
import com.codereview.user.User;
import com.codereview.user.UserRepository;
import com.codereview.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int OTP_MINUTES = 10;
    private static final String VERIFY_SUBJECT = "Code Master email verification";
    private static final String RESET_SUBJECT = "Code Master password reset";
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public void register(RegisterRequest request) {
        if (!PasswordPolicy.isValid(request.password())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, PasswordPolicy.MESSAGE);
        }
        String email = normalizeEmail(request.email());
        Optional<User> existing = userRepository.findByEmail(email);

        if (existing.isPresent()) {
            if (existing.get().isEnabled()) {
                throw new BusinessException(HttpStatus.CONFLICT, "Email is already registered");
            }
            sendOtp(existing.get(), VERIFY_SUBJECT, "Your verification code for Code Master.");
            return;
        }

        User user = new User(request.fullName().trim(), email, passwordEncoder.encode(request.password()));
        user.setEnabled(false);
        userRepository.save(user);
        sendOtp(user, VERIFY_SUBJECT, "Your verification code for Code Master.");
    }

    @Transactional
    public AuthResponse verifyEmail(VerifyOtpRequest request) {
        PasswordResetToken token = findValidOtp(request.email(), request.otp());
        User user = token.getUser();
        if (user.isEnabled()) {
            throw invalidOtp();
        }
        token.setUsed(true);
        user.setEnabled(true);
        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(this::invalidCredentials);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }
        if (!user.isEnabled()) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "Please verify your email first. Sign up again with the same email to get a new code.");
        }
        return buildAuthResponse(user);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(normalizeEmail(request.email()))
                .filter(User::isEnabled)
                .ifPresent(user -> sendOtp(user, RESET_SUBJECT, "Your password reset code for Code Master."));
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!PasswordPolicy.isValid(request.newPassword())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, PasswordPolicy.MESSAGE);
        }
        PasswordResetToken token = findValidOtp(request.email(), request.otp());
        User user = token.getUser();
        if (!user.isEnabled()) {
            throw invalidOtp();
        }
        token.setUsed(true);
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    private void sendOtp(User user, String subject, String purpose) {
        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        Instant expiresAt = Instant.now().plus(OTP_MINUTES, ChronoUnit.MINUTES);
        tokenRepository.save(new PasswordResetToken(user, otpHash(user.getEmail(), code), expiresAt));
        emailService.send(user.getEmail(), subject,
                purpose + " Your code is " + code + ". It expires in " + OTP_MINUTES + " minutes.");
    }

    private PasswordResetToken findValidOtp(String email, String otp) {
        String normalized = normalizeEmail(email);
        PasswordResetToken token = tokenRepository.findByTokenHash(otpHash(normalized, otp))
                .orElseThrow(this::invalidOtp);
        if (token.isUsed()
                || token.getExpiresAt().isBefore(Instant.now())
                || !token.getUser().getEmail().equals(normalized)) {
            throw invalidOtp();
        }
        return token;
    }

    private AuthResponse buildAuthResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user.getEmail()), UserResponse.from(user));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private BusinessException invalidCredentials() {
        return new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    private BusinessException invalidOtp() {
        return new BusinessException(HttpStatus.BAD_REQUEST, "The code is invalid or has expired");
    }

    private String otpHash(String email, String code) {
        return sha256(email + ":" + code.trim());
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}