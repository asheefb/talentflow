package com.asheef.talentflow.modules.verification.entity;

import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;


@Entity
@Setter
@Getter
@NoArgsConstructor
@Table(name = "otp_verification", indexes = {
        @Index(name = "idx_identifier_purpose", columnList = "identifier, purpose")
})
public class OtpVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String identifier;

    @Column(length = 255, nullable = false)
    private String otpHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OtpPurpose purpose;

    @Column(nullable = false)
    private Integer attempts = 0;

    private LocalDateTime resendAvailableAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime verifiedAt;

    @Column(nullable = false)
    private boolean isUsed = false;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    public OtpVerification(String identifier, String otpHash, OtpPurpose otpPurpose, LocalDateTime resendAvailableAt, LocalDateTime expiresAt) {
        this.identifier = identifier;
        this.otpHash = otpHash;
        this.purpose = otpPurpose;
        this.resendAvailableAt = resendAvailableAt;
        this.expiresAt = expiresAt;
    }
}
