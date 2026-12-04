package com.asheef.talentflow.modules.auth.controller;

import com.asheef.talentflow.modules.auth.dto.LoginRequestDto;
import com.asheef.talentflow.modules.auth.dto.LoginUserResponse;
import com.asheef.talentflow.modules.auth.dto.UserResponse;
import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;


    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginUserResponse> login(@RequestBody LoginRequestDto dto) {
        String token = authService.login(dto);
        Long tokenExpiration = authService.getTokenExpiration();
        LoginUserResponse response = new LoginUserResponse(token, "Bearer", tokenExpiration);
        return ApiResponse.ok(response);
    }
}
