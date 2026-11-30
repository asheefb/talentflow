package com.asheef.talentflow.modules.employee.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.common.dto.EmployeeListRequestDto;
import com.asheef.talentflow.common.dto.EmployeeRequestDto;
import com.asheef.talentflow.common.dto.EmployeeUpdateDto;
import com.asheef.talentflow.common.response.EmployeeResponseDto;
import com.asheef.talentflow.common.response.PageResponse;
import com.asheef.talentflow.modules.employee.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")   // Better to add version
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    public ApiResponse<String> onboardEmployee(@Valid @RequestBody EmployeeRequestDto employee) {

        String msg = employeeService.onboardEmployee(employee);
        return ApiResponse.ok(msg);
    }

    @GetMapping("/{id}")
    public ApiResponse<EmployeeResponseDto> getEmployeeById(@PathVariable Integer id) {

        EmployeeResponseDto employee = employeeService.getEmployeeById(id);
        return ApiResponse.ok(employee);
    }

    @PutMapping("/{id}")
    public ApiResponse<String> updateEmployee(@PathVariable Integer id, @Valid @RequestBody EmployeeUpdateDto employee) {

        String msg = employeeService.updateEmployee(id, employee);
        return ApiResponse.ok(msg);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<String> updateEmployeeStatus(@PathVariable Integer id, @RequestParam Integer status) {

        String msg = employeeService.updateEmployeeStatus(id, status);
        return ApiResponse.ok(msg);
    }

    @PatchMapping("/{id}/link-user")
    public ApiResponse<String> linkUserToEmployee(@PathVariable Integer id, @RequestParam Integer userId) {

        String msg = employeeService.linkUserToEmployee(id, userId);
        return ApiResponse.ok(msg);
    }

    @PatchMapping("/{id}/unlink-user")
    public ApiResponse<String> unlinkUserFromEmployee(@PathVariable Integer id) {

        String msg = employeeService.unlinkUserFromEmployee(id);
        return ApiResponse.ok(msg);
    }

    @GetMapping
    public ApiResponse<PageResponse<EmployeeResponseDto>> getAllEmployees(@ModelAttribute EmployeeListRequestDto employeeListRequestDto) {

        Page<EmployeeResponseDto> page = employeeService.getAllEmployees(employeeListRequestDto);
        PageResponse<EmployeeResponseDto> pageResponse = PageResponse.from(page);

        return ApiResponse.ok(pageResponse);
    }
}