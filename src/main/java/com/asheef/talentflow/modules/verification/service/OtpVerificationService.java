package com.asheef.talentflow.modules.verification.service;

import com.asheef.talentflow.modules.verification.entity.OtpVerification;
import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import com.asheef.talentflow.modules.verification.repository.OtpVerificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OtpVerificationService {

    @Value("${otp.expiry.seconds}")
    private long expirySeconds;

    @Value("${otp.resend.cooldown.seconds}")
    private long resendCooldownSeconds;

    private final SecureRandom random = new SecureRandom();

    private final PasswordEncoder passwordEncoder;

    private final OtpVerificationRepository otpVerificationRepository;

    public OtpVerificationService(PasswordEncoder passwordEncoder, OtpVerificationRepository otpVerificationRepository) {
        this.passwordEncoder = passwordEncoder;
        this.otpVerificationRepository = otpVerificationRepository;
    }

    public String generateOtp(int length) {

        if (length <= 0) {
            throw new IllegalArgumentException("OTP length must be positive");
        }

        StringBuilder otp = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            otp.append(random.nextInt(10));
        }

        return otp.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    private void saveOtp(String otp, String identifier, OtpPurpose purpose) {

        LocalDateTime now = LocalDateTime.now();

        Optional<OtpVerification> topOtp = otpVerificationRepository
                .findTopByIdentifierAndPurposeOrderByCreatedAtDesc(identifier, purpose);

        topOtp.ifPresent(oldOtp -> {

            if (oldOtp.getResendAvailableAt() != null &&
                    oldOtp.getResendAvailableAt().isAfter(now)) {
                throw new RuntimeException("Please wait before requesting another OTP");
            }

            if (!oldOtp.isUsed() && oldOtp.getExpiresAt().isAfter(now)) {
                oldOtp.setExpiresAt(now);
            }
        });

        String otpHash = passwordEncoder.encode(otp);

        LocalDateTime expiresAt = now.plusSeconds(expirySeconds);
        LocalDateTime resendAvailableAt = now.plusSeconds(resendCooldownSeconds);

        OtpVerification otpVerification = new OtpVerification(
                identifier, otpHash, purpose, resendAvailableAt, expiresAt);

        otpVerificationRepository.save(otpVerification);
    }

    public void verifyOtp(String identifier, String submittedOtp, OtpPurpose purpose) {

        OtpVerification otpVerification = otpVerificationRepository
                .findTopByIdentifierAndPurposeOrderByCreatedAtDesc(identifier, purpose)
                .orElseThrow(() -> new RuntimeException("No active OTP found. Please request a new OTP."));

        LocalDateTime now = LocalDateTime.now();

        if (!passwordEncoder.matches(submittedOtp, otpVerification.getOtpHash()) ||
                otpVerification.isUsed() ||
                !otpVerification.getExpiresAt().isAfter(now)) {
            throw new RuntimeException("Invalid OTP");
        }
    }

}
