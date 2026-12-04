package com.asheef.talentflow.modules.verification.service;

import com.asheef.talentflow.modules.verification.entity.OtpVerification;
import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import com.asheef.talentflow.modules.verification.repository.OtpVerificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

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

    private void saveOtp(String otp, String identifier, OtpPurpose purpose) {
        String otpHash = passwordEncoder.encode(otp);
        LocalDateTime now = LocalDateTime.now();

        LocalDateTime expiresAt = now.plusSeconds(expirySeconds);
        LocalDateTime resendAvailableAt = now.plusSeconds(resendCooldownSeconds);
        OtpVerification otpVerification = new OtpVerification(
                identifier, otpHash, purpose, resendAvailableAt, expiresAt
        );

        otpVerificationRepository.save(otpVerification);
    }

}
