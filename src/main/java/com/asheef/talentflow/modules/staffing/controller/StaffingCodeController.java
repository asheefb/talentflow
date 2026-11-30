package com.asheef.talentflow.modules.staffing.controller;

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
    public ResponseEntity<ResponseDto> createStaffingCode(@RequestBody @Valid StaffingCodeDto staffingCodeDto) {

        String msg = staffingCodeService.createStaffingCode(staffingCodeDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseDto(Boolean.TRUE, HttpStatus.CREATED.value(), msg));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseDto> updateStaffingCode(@PathVariable String id, @RequestBody StaffingCodeUpdateDto staffingCodeDto) {
        String msg = staffingCodeService.updateStaffingCode(Integer.valueOf(id), staffingCodeDto);
        return ResponseEntity.
                ok(new ResponseDto(Boolean.TRUE, HttpStatus.OK.value(), msg));
    }

    @PatchMapping("/activate-inactivate/{id}")
    public ResponseEntity<ResponseDto> activateInactivateStaffingCode(@PathVariable String id, @RequestParam("isActive") String isActive) {
        String msg = staffingCodeService.activateInactivateStaffingCode(Integer.valueOf(id), isActive);
        return ResponseEntity.
                ok(new ResponseDto(Boolean.TRUE, HttpStatus.OK.value(), msg));
    }

    @PatchMapping("/approve/{id}")
    public ResponseEntity<ResponseDto> approveStaffingCode(@PathVariable String id, @RequestParam("status") String status) {
        String msg = staffingCodeService.approveStaffingCode(Integer.valueOf(id), status);
        return ResponseEntity.
                ok(new ResponseDto(Boolean.TRUE, HttpStatus.OK.value(), msg));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseDto> getStaffingCodeById(@PathVariable String id) {
        
        return ResponseEntity.
                ok(new ResponseDto(Boolean.TRUE, HttpStatus.OK.value(), "msg"));
    }

    @GetMapping
    public ResponseEntity<ResponseDto> getAllStaffingCodes(@ModelAttribute StaffingCodeListDto staffingCodeListDto) {
        return ResponseEntity.
                ok(new ResponseDto(Boolean.TRUE, HttpStatus.OK.value(), "msg"));
    }

    @PostMapping("/map-to-employee")
    public ResponseEntity<ResponseDto> mapStaffingCodeToEmployee(@RequestBody @Valid StaffingCodeToEmployeeDto dto) {
        String msg = staffingCodeService.mapStaffingCodeToEmployee(dto.getStaffingCodeId(), dto.getEmployeeId());
        return ResponseEntity.
                ok(new ResponseDto(Boolean.TRUE, HttpStatus.OK.value(), msg));
    }
}
