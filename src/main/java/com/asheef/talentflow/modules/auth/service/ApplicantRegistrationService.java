package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.common.enums.Role;
import com.asheef.talentflow.modules.auth.dto.ApplicantRegistrationRequest;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import com.asheef.talentflow.modules.verification.service.OtpVerificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicantRegistrationService {
    private final UserAccountService userAccountService;

    private final OtpVerificationService otpVerificationService;

    public ApplicantRegistrationService(UserAccountService userAccountService, OtpVerificationService otpVerificationService) {
        this.userAccountService = userAccountService;
        this.otpVerificationService = otpVerificationService;
    }

    @Transactional
    public String registerApplicant(ApplicantRegistrationRequest registrationRequest) {
        LoginUser account = userAccountService.createAccount(registrationRequest.getFullName(),
                registrationRequest.getEmail(), registrationRequest.getPassword(),
                Role.CANDIDATE, false, false);

        otpVerificationService.generateAndSaveOtp(account.getEmail(), OtpPurpose.EMAIL_VERIFICATION);


        return "Registration successful. Please verify your email.";
    }

}
