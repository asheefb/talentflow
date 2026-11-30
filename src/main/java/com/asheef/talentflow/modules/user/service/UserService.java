package com.asheef.talentflow.modules.user.service;

import com.asheef.talentflow.entity.StaffingCodeDetails;
import com.asheef.talentflow.entity.User;
import com.asheef.talentflow.modules.user.dto.UserActivateDto;

public interface UserService {
    void createUser(StaffingCodeDetails staffingCodeDetails);

    void activateUserForEmployee(User user, StaffingCodeDetails staffingCodeDetails);

    void resetUserToStaffingCode(User user, StaffingCodeDetails staffingCodeDetails);

    String activateUserLogin(Integer userId, UserActivateDto userActivateDto);
}
