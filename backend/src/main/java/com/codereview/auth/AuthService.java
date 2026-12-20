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
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int OTP_MINUTES = 10;
    private static final String VERIFY_SUBJECT = "Code Master email verification";
    private static final String RESET_SUBJECT = "Code Master password reset";
    private final UserRepository userRepository;
    private final PendingRegistrationRepository pendingRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public String register(RegisterRequest request) {
        if (!PasswordPolicy.isValid(request.password())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, PasswordPolicy.MESSAGE);
        }
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "This email is already registered. Please sign in instead.");
        }

        String token = request.pendingToken() == null ? "" : request.pendingToken().trim();
        PendingRegistration current = token.isEmpty()
                ? null
                : pendingRepository.findByToken(token).orElse(null);

        Optional<PendingRegistration> sameEmail = pendingRepository.findByEmail(email);
        if (sameEmail.isPresent() && (current == null || !sameEmail.get().getId().equals(current.getId()))) {
            if (sameEmail.get().getExpiresAt().isAfter(Instant.now())) {
                throw new BusinessException(HttpStatus.CONFLICT,
                        "A sign-up for this email is already in progress. Check your inbox for the code, "
                                + "or wait a few minutes and try again.");
            }
            pendingRepository.delete(sameEmail.get());
            pendingRepository.flush();
        }

        PendingRegistration pending = current != null ? current : new PendingRegistration();
        if (current == null) {
            pending.setToken(UUID.randomUUID().toString());
        }
        pending.setEmail(email);
        pending.setFullName(request.fullName().trim());
        pending.setPasswordHash(passwordEncoder.encode(request.password()));
        sendNewCode(pending, VERIFY_SUBJECT, "Your verification code for Code Master.");
        pendingRepository.save(pending);
        return pending.getToken();
    }

    @Transactional
    public void resendVerificationCode(ForgotPasswordRequest request) {
        pendingRepository.findByEmail(normalizeEmail(request.email()))
                .ifPresent(pending -> {
                    sendNewCode(pending, VERIFY_SUBJECT, "Your verification code for Code Master.");
                    pendingRepository.save(pending);
                });
    }

    @Transactional
    public AuthResponse verifyEmail(VerifyOtpRequest request) {
        String email = normalizeEmail(request.email());
        PendingRegistration pending = pendingRepository.findByEmail(email)
                .orElseThrow(this::invalidOtp);

        if (pending.getExpiresAt().isBefore(Instant.now())
                || !pending.getOtpHash().equals(otpHash(email, request.otp()))) {
            throw invalidOtp();
        }
        if (userRepository.existsByEmail(email)) {
            pendingRepository.delete(pending);
            throw new BusinessException(HttpStatus.CONFLICT,
                    "This email is already registered. Please sign in instead.");
        }

        User user = new User(pending.getFullName(), email, pending.getPasswordHash());
        user.setEnabled(true);
        user.setEmailVerified(true);
        userRepository.save(user);
        pendingRepository.delete(pending);
        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(this::invalidCredentials);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }
        if (!user.isEmailVerified()) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "Please verify your email first, or sign in with Google or GitHub using this email.");
        }
        if (!user.isEnabled()) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "This account has been disabled. Please contact an administrator.");
        }
        return buildAuthResponse(user);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(normalizeEmail(request.email()))
                .filter(user -> user.isEnabled() && user.isEmailVerified())
                .ifPresent(user -> {
                    String code = generateCode();
                    Instant expiresAt = Instant.now().plus(OTP_MINUTES, ChronoUnit.MINUTES);
                    tokenRepository.save(new PasswordResetToken(user, otpHash(user.getEmail(), code), expiresAt));
                    emailService.send(user.getEmail(), RESET_SUBJECT,
                            "Your password reset code for Code Master. Your code is " + code
                                    + ". It expires in " + OTP_MINUTES + " minutes.");
                });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!PasswordPolicy.isValid(request.newPassword())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, PasswordPolicy.MESSAGE);
        }
        PasswordResetToken token = findValidOtp(request.email(), request.otp());
        User user = token.getUser();
        if (!user.isEnabled() || !user.isEmailVerified()) {
            throw invalidOtp();
        }
        token.setUsed(true);
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    private void sendNewCode(PendingRegistration pending, String subject, String purpose) {
        String code = generateCode();
        pending.setOtpHash(otpHash(pending.getEmail(), code));
        pending.setExpiresAt(Instant.now().plus(OTP_MINUTES, ChronoUnit.MINUTES));
        emailService.send(pending.getEmail(), subject,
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

    private String generateCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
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