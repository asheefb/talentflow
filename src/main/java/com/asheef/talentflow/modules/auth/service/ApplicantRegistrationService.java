package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.common.enums.Role;
import com.asheef.talentflow.modules.auth.dto.request.AccountActivationRequestDto;
import com.asheef.talentflow.modules.auth.dto.request.ApplicantRegistrationRequest;
import com.asheef.talentflow.modules.auth.dto.response.AuthenticationResponse;
import com.asheef.talentflow.modules.auth.dto.response.CreatedSessionDto;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.repository.LoginUserRepository;
import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import com.asheef.talentflow.modules.verification.service.OtpVerificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Service
public class ApplicantRegistrationService {
    private final UserAccountService userAccountService;

    private final OtpVerificationService otpVerificationService;

    private final LoginUserRepository loginUserRepository;

    private final AuthService authService;

    private final SessionService sessionService;

    public ApplicantRegistrationService(UserAccountService userAccountService, OtpVerificationService otpVerificationService, LoginUserRepository loginUserRepository, AuthService authService, SessionService sessionService) {
        this.userAccountService = userAccountService;
        this.otpVerificationService = otpVerificationService;
        this.loginUserRepository = loginUserRepository;

        this.authService = authService;
        this.sessionService = sessionService;
    }

    @Transactional
    public String registerApplicant(ApplicantRegistrationRequest registrationRequest) {
        LoginUser account = userAccountService.createAccount(registrationRequest.getFullName(),
                registrationRequest.getEmail(), registrationRequest.getPassword(),
                Role.CANDIDATE, false, false);

        otpVerificationService.generateAndSaveOtp(account.getEmail(), OtpPurpose.EMAIL_VERIFICATION);

        return "Registration successful. Please verify your email.";
    }

    @Transactional
    public AuthenticationResponse activateAccount(AccountActivationRequestDto dto) throws NoSuchAlgorithmException {

        LoginUser loginUser = loginUserRepository.findByEmail(dto.getIdentifier())
                .orElseThrow(() -> new RuntimeException("User Not Found"));

        otpVerificationService.verifyOtp(dto.getIdentifier(), dto.getOtp(), OtpPurpose.EMAIL_VERIFICATION);

        loginUser.setActive(true);
        loginUser.setEmailVerified(true);
        loginUser.setEmailVerifiedAt(LocalDateTime.now());

        String token = authService.generateTokenForVerifiedUser(loginUser);

        Long tokenExpiration = authService.getTokenExpiration();
        CreatedSessionDto session = sessionService.createSession(loginUser.getId(), dto.getDeviceInfo());
        return new AuthenticationResponse(token, session.refreshToken(), "Bearer", tokenExpiration);
    }

}
