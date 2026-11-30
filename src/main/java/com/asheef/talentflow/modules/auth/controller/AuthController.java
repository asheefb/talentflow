package com.asheef.talentflow.modules.auth.controller;

import com.asheef.talentflow.modules.auth.dto.RegisterRequest;
import com.asheef.talentflow.modules.auth.dto.UserResponse;
import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;


    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ApiResponse.ok(authService.register(req));
    }


}
