package com.asheef.talentflow.modules.verification.service;

import com.asheef.talentflow.common.exception.InvalidOtpException;
import com.asheef.talentflow.common.service.EmailService;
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

    @Value("${otp.max.attempts}")
    private int maxAttempts;

    private final SecureRandom random = new SecureRandom();

    private final PasswordEncoder passwordEncoder;

    private final OtpVerificationRepository otpVerificationRepository;

    private final EmailService emailService;

    public OtpVerificationService(PasswordEncoder passwordEncoder, OtpVerificationRepository otpVerificationRepository, EmailService emailService) {
        this.passwordEncoder = passwordEncoder;
        this.otpVerificationRepository = otpVerificationRepository;
        this.emailService = emailService;
    }

    @Transactional(rollbackFor = Exception.class)
    public void generateAndSaveOtp(String identifier, OtpPurpose purpose) {
        String otp = generateOtp(6);
        saveOtp(otp, identifier, purpose);

        String subject;
        String message;

        if (purpose == OtpPurpose.EMAIL_VERIFICATION) {
            subject = "Email OTP Verification";
            message = "Your email verification OTP is:";
        } else {
            subject = "Password Reset OTP";
            message = "Your password reset OTP is:";
        }

        String body = """
                Hello,
                
                Thank you for using TalentFlow!
                
                %s %s
                
                This OTP is valid for %d minutes. Please do not share it with anyone.
                
                If you didn't request this, you can safely ignore this email.
                
                Regards,
                TalentFlow Team
                """.formatted(message, otp, expirySeconds / 60);

        emailService.sendPlainMail(identifier, subject, body);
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

    @Transactional(noRollbackFor = InvalidOtpException.class)
    public void verifyOtp(String identifier, String submittedOtp, OtpPurpose purpose) {

        if (submittedOtp == null || submittedOtp.isBlank()) {
            throw new InvalidOtpException("Invalid OTP");
        }

        OtpVerification otpVerification = otpVerificationRepository
                .findTopByIdentifierAndPurposeOrderByCreatedAtDesc(identifier, purpose)
                .orElseThrow(() -> new RuntimeException("No active OTP found. Please request a new OTP."));

        LocalDateTime now = LocalDateTime.now();

        if (otpVerification.isUsed()) {
            throw new RuntimeException("OTP already used. Please request a new one.");
        }

        if (!otpVerification.getExpiresAt().isAfter(now)) {
            throw new RuntimeException("OTP expired. Please request a new one.");
        }

        if (otpVerification.getAttempts() >= maxAttempts) {
            throw new RuntimeException("Maximum OTP attempts exceeded. Please request a new OTP.");
        }

        if (!passwordEncoder.matches(submittedOtp, otpVerification.getOtpHash())) {
            otpVerification.setAttempts(otpVerification.getAttempts() + 1);
            throw new InvalidOtpException("Invalid OTP");
        }

        otpVerification.setUsed(true);
        otpVerification.setVerifiedAt(now);
    }

}