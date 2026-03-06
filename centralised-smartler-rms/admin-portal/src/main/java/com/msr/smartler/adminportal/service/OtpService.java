package com.msr.smartler.adminportal.service;

import com.msr.smartler.adminportal.entity.Otp;
import com.msr.smartler.adminportal.entity.User;
import com.msr.smartler.adminportal.repository.OtpRepository;
import com.msr.smartler.adminportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final OtpRepository otpRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.otp.expiry-minutes:5}")
    private int expiryMinutes;

    @Value("${app.otp.length:6}")
    private int otpLength;

    /** When set (e.g. in dev), this code is always accepted for OTP verification. No email needed. */
    @Value("${app.otp.static-code:}")
    private String staticCode;

    @Transactional
    public void createAndSendOtp(User user) {
        if (user == null || user.getId() == null) {
            log.error("Cannot create OTP: user is null or missing id");
            return;
        }
        String code = isStaticOtpEnabled() ? staticCode.trim() : generateOtp();
        Instant expiry = Instant.now().plusSeconds(expiryMinutes * 60L);
        Otp otp = Otp.builder()
                .user(user)
                .otpCode(code)
                .expiryTime(expiry)
                .used(false)
                .build();
        otpRepository.save(otp);
        log.info("Generated OTP record for userId={}, recipient={}, expiresAt={}, staticOtp={}",
                user.getId(), maskEmail(user.getEmail()), expiry, isStaticOtpEnabled());
        if (!isStaticOtpEnabled()) {
            try {
                emailService.sendOtpEmail(user.getEmail(), code);
                log.info("Queued async OTP email dispatch for userId={}, recipient={}",
                        user.getId(), maskEmail(user.getEmail()));
            } catch (Exception ex) {
                log.error("Failed to queue OTP email dispatch for userId={}, recipient={}",
                        user.getId(), maskEmail(user.getEmail()), ex);
            }
        } else {
            log.warn("Static OTP mode is enabled. Email dispatch is skipped for userId={}", user.getId());
        }
    }

    @Transactional
    public boolean validateOtp(Long userId, String code) {
        if (code == null || code.isBlank()) return false;
        String entered = code.trim();
        if (isStaticOtpEnabled() && staticCode.trim().equals(entered)) {
            log.info("Static OTP accepted for user id {}", userId);
            return true;
        }
        List<Otp> validOtps = otpRepository.findValidOtpsByUserId(userId, Instant.now());
        Otp match = validOtps.stream()
                .filter(o -> entered.equals(o.getOtpCode()))
                .findFirst()
                .orElse(null);
        if (match == null) {
            log.warn("Invalid or expired OTP attempt for user id {}", userId);
            return false;
        }
        otpRepository.markAsUsed(match.getId());
        log.info("OTP validated for user id {}", userId);
        return true;
    }

    private boolean isStaticOtpEnabled() {
        return staticCode != null && !staticCode.isBlank();
    }

    @Transactional
    public void resendOtp(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            log.warn("Resend OTP requested for unknown user id {}", userId);
            return;
        }
        otpRepository.markAllUsedByUserId(userId);
        createAndSendOtp(user);
    }

    private String generateOtp() {
        StringBuilder sb = new StringBuilder(otpLength);
        for (int i = 0; i < otpLength; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    private String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "***";
        }
        int at = email.indexOf('@');
        if (at <= 1) {
            return "***";
        }
        return email.charAt(0) + "***" + email.substring(at - 1);
    }
}
