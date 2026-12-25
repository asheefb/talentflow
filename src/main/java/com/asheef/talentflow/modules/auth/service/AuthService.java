package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.modules.auth.dto.request.LoginRequestDto;
import com.asheef.talentflow.modules.auth.dto.request.RefreshTokenRequest;
import com.asheef.talentflow.modules.auth.dto.request.ResetPasswordDto;
import com.asheef.talentflow.modules.auth.dto.response.ActiveSessionResponse;
import com.asheef.talentflow.modules.auth.dto.response.AuthenticationResponse;
import com.asheef.talentflow.modules.auth.dto.response.CreatedSessionDto;
import com.asheef.talentflow.modules.auth.dto.response.SessionDto;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.security.CustomUserDetails;
import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import com.asheef.talentflow.modules.verification.service.OtpVerificationService;
import com.asheef.talentflow.security.jwt.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final LoginAttemptService loginAttemptService;

    private final UserAccountService userAccountService;
    private final OtpVerificationService otpVerificationService;
    private final PasswordEncoder passwordEncoder;
    private final SessionService sessionService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService, LoginAttemptService loginAttemptService, UserAccountService userAccountService, OtpVerificationService otpVerificationService, PasswordEncoder passwordEncoder, SessionService sessionService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.loginAttemptService = loginAttemptService;
        this.userAccountService = userAccountService;
        this.otpVerificationService = otpVerificationService;
        this.passwordEncoder = passwordEncoder;
        this.sessionService = sessionService;
    }

    public AuthenticationResponse login(LoginRequestDto dto) {
        UsernamePasswordAuthenticationToken upAuthToken = new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword());
        try {
            Authentication authenticate = authenticationManager.authenticate(upAuthToken);

            loginAttemptService.loginSucceeded(dto.getEmail());

            String accessToken = jwtService.generateToken(authenticate);
            Long tokenExpiration = getTokenExpiration();

            CustomUserDetails userDetails = (CustomUserDetails) authenticate.getPrincipal();

            CreatedSessionDto session = sessionService.createSession(userDetails.getId(), dto.getDeviceInfo());
            return new AuthenticationResponse(accessToken, session.refreshToken(), "Bearer", tokenExpiration);

        } catch (BadCredentialsException exception) {

            loginAttemptService.loginFailed(dto.getEmail());

            throw exception;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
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

        sessionService.logoutAll(loginUser.getId());
    }

    public AuthenticationResponse refreshToken(RefreshTokenRequest request) throws NoSuchAlgorithmException {
        SessionDto session = sessionService.validateRefreshToken(request.refreshToken());

        LoginUser loginUser = userAccountService.findById(session.userId());

        CustomUserDetails userDetails = new CustomUserDetails(loginUser);

        if (!userDetails.isEnabled() || !userDetails.isAccountNonLocked() || !userDetails.isAccountNonExpired() || !userDetails.isCredentialsNonExpired()) {
            throw new RuntimeException("Account is not eligible for authentication");
        }
        String jwt = generateTokenForVerifiedUser(loginUser);
        Long expiration = getTokenExpiration();

        CreatedSessionDto createdSessionDto = sessionService.rotateRefreshToken(session);

        return new AuthenticationResponse(jwt, createdSessionDto.refreshToken(), "Bearer", expiration);
    }

    public String logout(RefreshTokenRequest request) throws NoSuchAlgorithmException, AccessDeniedException {
        SessionDto session = sessionService.validateRefreshToken(request.refreshToken());

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (!userDetails.getId().equals(session.userId())) {
            throw new AccessDeniedException("Invalid session");
        }

        sessionService.logout(session.userId(), session.sessionId());
        return "Logged out Successfully";
    }

    public String logoutAll() {
        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userDetails.getId();

        sessionService.logoutAll(userId);

        return "Logged out from all device";
    }

    public List<ActiveSessionResponse> getAllActiveSessions() {
        List<ActiveSessionResponse> activeSessions = new ArrayList<>();
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Long userId = userDetails.getId();

        List<SessionDto> allActiveSessions = sessionService.getAllActiveSessions(userId);

        allActiveSessions.forEach(session -> {
            activeSessions.add(new ActiveSessionResponse(
                    session.sessionId(),
                    session.deviceInfo(),
                    session.createdAt(),
                    session.lastUsedAt())
            );
        });

        return activeSessions;
    }
}