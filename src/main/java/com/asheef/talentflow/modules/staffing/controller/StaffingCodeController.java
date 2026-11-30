package com.asheef.talentflow.modules.staffing.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.common.dto.StaffingCodeDto;
import com.asheef.talentflow.common.dto.StaffingCodeListDto;
import com.asheef.talentflow.common.dto.StaffingCodeToEmployeeDto;
import com.asheef.talentflow.common.dto.StaffingCodeUpdateDto;
import com.asheef.talentflow.modules.staffing.service.StaffingCodeService;
import com.asheef.talentflow.utils.ResponseDto;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staffing-codes")
public class StaffingCodeController {

    public final StaffingCodeService staffingCodeService;

    public StaffingCodeController(StaffingCodeService staffingCodeService) {
        this.staffingCodeService = staffingCodeService;
    }

    @PostMapping
    public ApiResponse<String> createStaffingCode(@RequestBody @Valid StaffingCodeDto staffingCodeDto) {

        String msg = staffingCodeService.createStaffingCode(staffingCodeDto);
        return ApiResponse.ok(msg);
    }

    @PutMapping("/{id}")
    public ApiResponse<String> updateStaffingCode(@PathVariable String id, @RequestBody StaffingCodeUpdateDto staffingCodeDto) {
        String msg = staffingCodeService.updateStaffingCode(Integer.valueOf(id), staffingCodeDto);
        return ApiResponse.ok(msg);
    }

    @PatchMapping("/activate-inactivate/{id}")
    public ApiResponse<String> activateInactivateStaffingCode(@PathVariable String id, @RequestParam("isActive") String isActive) {
        String msg = staffingCodeService.activateInactivateStaffingCode(Integer.valueOf(id), isActive);
        return ApiResponse.ok(msg);
    }

    @PatchMapping("/approve/{id}")
    public ApiResponse<String> approveStaffingCode(@PathVariable String id, @RequestParam("status") String status) {
        String msg = staffingCodeService.approveStaffingCode(Integer.valueOf(id), status);
        return ApiResponse.ok(msg);
    }

    @GetMapping("/{id}")
    public ApiResponse<String> getStaffingCodeById(@PathVariable String id) {

        return ApiResponse.ok("msg");
    }

    @GetMapping
    public ApiResponse<String> getAllStaffingCodes(@ModelAttribute StaffingCodeListDto staffingCodeListDto) {
        return ApiResponse.ok("msg");
    }

    @PostMapping("/map-to-employee")
    public ApiResponse<String> mapStaffingCodeToEmployee(@RequestBody @Valid StaffingCodeToEmployeeDto dto) {
        String msg = staffingCodeService.mapStaffingCodeToEmployee(dto.getStaffingCodeId(), dto.getEmployeeId());
        return ApiResponse.ok(msg);
    }
}
