package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.modules.auth.dto.LoginRequestDto;
import com.asheef.talentflow.modules.auth.dto.ResetPasswordDto;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.security.CustomUserDetails;
import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import com.asheef.talentflow.modules.verification.service.OtpVerificationService;
import com.asheef.talentflow.security.jwt.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final LoginAttemptService loginAttemptService;

    private final UserAccountService userAccountService;
    private final OtpVerificationService otpVerificationService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService, LoginAttemptService loginAttemptService, UserAccountService userAccountService, OtpVerificationService otpVerificationService, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.loginAttemptService = loginAttemptService;
        this.userAccountService = userAccountService;
        this.otpVerificationService = otpVerificationService;
        this.passwordEncoder = passwordEncoder;
    }

    public String login(LoginRequestDto dto) {
        UsernamePasswordAuthenticationToken upAuthToken = new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword());
        try {
            Authentication authenticate = authenticationManager.authenticate(upAuthToken);

            loginAttemptService.loginSucceeded(dto.getEmail());

            return jwtService.generateToken(authenticate);

        } catch (BadCredentialsException exception) {

            loginAttemptService.loginFailed(dto.getEmail());

            throw exception;
        }
    }

    public Long getTokenExpiration() {
        return jwtService.getExpiration();
    }

    public String generateTokenForVerifiedUser(LoginUser loginUser) {
        CustomUserDetails userDetails = new CustomUserDetails(loginUser);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        return jwtService.generateToken(authentication);
    }


    public void forgotPassword(String email) {
        LoginUser loginUser = userAccountService.findByEmail(email)
                .orElse(null);

        if (loginUser == null || !loginUser.isActive() || !loginUser.isEmailVerified()) {
            return;
        }
        otpVerificationService.generateAndSaveOtp(loginUser.getEmail(), OtpPurpose.PASSWORD_RESET);
    }

    @Transactional
    public void resetPassword(ResetPasswordDto dto) {

        LoginUser loginUser = userAccountService.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid request"));

        otpVerificationService.verifyOtp(loginUser.getEmail(), dto.getOtp(), OtpPurpose.PASSWORD_RESET);

        loginUser.setPassword(passwordEncoder.encode(dto.getNewPassword()));
    }
}
