package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.modules.auth.dto.LoginRequestDto;
import com.asheef.talentflow.security.jwt.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public String login(LoginRequestDto dto) {
        UsernamePasswordAuthenticationToken upAuthToken = new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword());
        Authentication authenticate = authenticationManager.authenticate(upAuthToken);

        return jwtService.generateToken(authenticate);
    }

    public Long getTokenExpiration() {
        return jwtService.getExpiration();
    }

}
