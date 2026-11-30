package com.asheef.talentflow.modules.user.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.user.dto.UserActivateDto;
import com.asheef.talentflow.modules.user.service.UserService;
import jakarta.validation.Valid;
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
