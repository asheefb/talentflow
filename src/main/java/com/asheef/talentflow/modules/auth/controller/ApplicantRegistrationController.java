package com.asheef.talentflow.modules.auth.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.auth.dto.request.AccountActivationRequestDto;
import com.asheef.talentflow.modules.auth.dto.request.ApplicantRegistrationRequest;
import com.asheef.talentflow.modules.auth.dto.response.AuthenticationResponse;
import com.asheef.talentflow.modules.auth.service.ApplicantRegistrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.NoSuchAlgorithmException;

@RestController
@RequestMapping("/api/auth/applicant")
public class ApplicantRegistrationController {

    private final ApplicantRegistrationService applicantRegistrationService;

    public ApplicantRegistrationController(ApplicantRegistrationService applicantRegistrationService) {
        this.applicantRegistrationService = applicantRegistrationService;
    }

    @PostMapping("/register")
    public ApiResponse<String> registerApplicant(@Valid @RequestBody ApplicantRegistrationRequest dto) {

        String response = applicantRegistrationService.registerApplicant(dto);

        return ApiResponse.ok(response);
    }

    @PostMapping("/verify-email")
    public ApiResponse<AuthenticationResponse> verifyEmail(@Valid @RequestBody AccountActivationRequestDto dto) throws NoSuchAlgorithmException {

        AuthenticationResponse response = applicantRegistrationService.activateAccount(dto);

        return ApiResponse.ok(response);
    }
}