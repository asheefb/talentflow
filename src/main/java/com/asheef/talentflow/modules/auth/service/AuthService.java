package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.common.dto.RegisterRequest;
import com.asheef.talentflow.common.dto.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest req);
}
