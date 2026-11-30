package com.asheef.talentflow.modules.staffing.service;

import com.asheef.talentflow.common.dto.StaffingCodeDto;
import com.asheef.talentflow.common.dto.StaffingCodeUpdateDto;

public interface StaffingCodeService {

    String createStaffingCode(StaffingCodeDto staffingCodeDto);

    String updateStaffingCode(Integer id, StaffingCodeUpdateDto staffingCodeDto);

    String activateInactivateStaffingCode(Integer id, String isActive);

    String approveStaffingCode(Integer id, String status);

    String mapStaffingCodeToEmployee(Integer staffingCodeId, Integer employeeId);
}
