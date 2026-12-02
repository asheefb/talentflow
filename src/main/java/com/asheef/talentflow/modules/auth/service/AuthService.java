package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.modules.auth.dto.LoginRequestDto;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;

    public AuthService(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    public Authentication login(LoginRequestDto dto) {
        UsernamePasswordAuthenticationToken upAuthToken = new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword());
        return authenticationManager.authenticate(upAuthToken);
    }

}
