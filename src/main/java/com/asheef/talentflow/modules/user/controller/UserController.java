package com.asheef.talentflow.modules.user.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.common.dto.UserActivateDto;
import com.asheef.talentflow.modules.user.service.UserService;
import com.asheef.talentflow.utils.ResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/activate-login/{userId}")
    public ApiResponse<String> activateUserLogin(@PathVariable Integer userId, @Valid @RequestBody UserActivateDto userActivateDto) {

        String msg = userService.activateUserLogin(userId, userActivateDto);
        return ApiResponse.ok(msg);
    }

}
