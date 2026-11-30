package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.modules.auth.dto.RegisterRequest;
import com.asheef.talentflow.modules.auth.dto.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest req);
}
