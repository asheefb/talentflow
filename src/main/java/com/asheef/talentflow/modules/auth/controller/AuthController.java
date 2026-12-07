package com.asheef.talentflow.modules.auth.controller;

import com.asheef.talentflow.modules.auth.dto.ForgotPasswordDto;
import com.asheef.talentflow.modules.auth.dto.LoginRequestDto;
import com.asheef.talentflow.modules.auth.dto.LoginUserResponse;
import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.auth.dto.ResendOtpRequestDto;
import com.asheef.talentflow.modules.auth.service.AuthService;
import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import com.asheef.talentflow.modules.verification.service.OtpVerificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    private final OtpVerificationService otpVerificationService;


    public AuthController(AuthService authService, OtpVerificationService otpVerificationService) {
        this.authService = authService;
        this.otpVerificationService = otpVerificationService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginUserResponse> login(@RequestBody LoginRequestDto dto) {
        String token = authService.login(dto);
        Long tokenExpiration = authService.getTokenExpiration();
        LoginUserResponse response = new LoginUserResponse(token, "Bearer", tokenExpiration);
        return ApiResponse.ok(response);
    }

    @PostMapping("/resend-otp")
    public ApiResponse<String> resendOtp(@Valid @RequestBody ResendOtpRequestDto request) {

        otpVerificationService.generateAndSaveOtp(request.getEmail(), OtpPurpose.EMAIL_VERIFICATION);

        return ApiResponse.ok("Otp Sent Success");
    }

    @PostMapping("forgot-password")
    public ApiResponse<String> forgotPassword(@Valid @RequestBody ForgotPasswordDto dto) {
        authService.forgotPassword(dto.getEmail());

        return ApiResponse.ok(
                "If the account exists, a password reset OTP has been sent to your registered email."
        );
    }
}
