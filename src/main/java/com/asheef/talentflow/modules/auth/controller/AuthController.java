package com.asheef.talentflow.modules.auth.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.auth.dto.request.*;
import com.asheef.talentflow.modules.auth.dto.response.ActiveSessionResponse;
import com.asheef.talentflow.modules.auth.dto.response.AuthenticationResponse;
import com.asheef.talentflow.modules.auth.service.AuthService;
import com.asheef.talentflow.modules.verification.service.OtpVerificationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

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
    public ApiResponse<AuthenticationResponse> login(@RequestBody LoginRequestDto dto) {
        AuthenticationResponse login = authService.login(dto);

        return ApiResponse.ok(login);
    }

    @PostMapping("/resend-otp")
    public ApiResponse<String> resendOtp(@Valid @RequestBody ResendOtpRequestDto request) {

        otpVerificationService.generateAndSaveOtp(request.getEmail(), request.getOtpPurpose());

        return ApiResponse.ok("Otp Sent Success");
    }

    @PostMapping("forgot-password")
    public ApiResponse<String> forgotPassword(@Valid @RequestBody ForgotPasswordDto dto) {
        authService.forgotPassword(dto.getEmail());

        return ApiResponse.ok(
                "If the account exists, a password reset OTP has been sent to your registered email."
        );
    }

    @PostMapping("reset-password")
    public ApiResponse<String> resetPassword(@Valid @RequestBody ResetPasswordDto dto) {
        authService.resetPassword(dto);
        return ApiResponse.ok("Password reset successfully. Please log in again.");
    }

    @PostMapping("refresh")
    public ApiResponse<AuthenticationResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) throws NoSuchAlgorithmException {
        return ApiResponse.ok(authService.refreshToken(request));
    }

    @PostMapping("logout")
    public ApiResponse<String> logout(@Valid @RequestBody RefreshTokenRequest request) throws NoSuchAlgorithmException, AccessDeniedException {
        String msg = authService.logout(request);
        return ApiResponse.ok(msg);
    }

    @PostMapping("logout-all")
    public ApiResponse<String> logoutAll() {
        String msg = authService.logoutAll();

        return ApiResponse.ok(msg);
    }

    @GetMapping("sessions")
    public ApiResponse<List<ActiveSessionResponse>> getAllActiveSessions() {
        List<ActiveSessionResponse> activeSessions = authService.getAllActiveSessions();

        return ApiResponse.ok(activeSessions);
    }
}
