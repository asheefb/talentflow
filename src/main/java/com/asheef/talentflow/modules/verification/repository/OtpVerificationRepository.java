package com.asheef.talentflow.modules.verification.repository;

import com.asheef.talentflow.modules.verification.entity.OtpVerification;
import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findTopByIdentifierAndPurposeOrderByCreatedAtDesc(
            String identifier,
            OtpPurpose purpose
    );
}