package com.asheef.talentflow.modules.job.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.job.dto.request.DepartmentRequest;
import com.asheef.talentflow.modules.job.dto.response.DepartmentResponse;
import com.asheef.talentflow.modules.job.dto.request.DepartmentSearchRequest;
import com.asheef.talentflow.modules.job.service.DepartmentMasterService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/departments")
public class DepartmentMasterController {

    private final DepartmentMasterService departmentMasterService;

    public DepartmentMasterController(DepartmentMasterService departmentMasterService) {
        this.departmentMasterService = departmentMasterService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(@Valid @RequestBody DepartmentRequest request) {

        DepartmentResponse response = departmentMasterService.createDepartment(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ApiResponse<DepartmentResponse> getDepartmentById(@PathVariable Long id) {

        DepartmentResponse response = departmentMasterService.getDepartmentById(id);

        return ApiResponse.ok(response);
    }

    @PutMapping("/{id}")
    public ApiResponse<DepartmentResponse> updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentRequest request) {

        DepartmentResponse response = departmentMasterService.updateDepartment(id, request);

        return ApiResponse.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<String> updateDepartmentStatus(@PathVariable Long id, @RequestParam Boolean isActive) {

        departmentMasterService.updateDepartmentStatus(id, isActive);

        return ApiResponse.ok(
                isActive ? "Department activated successfully" : "Department deactivated successfully");
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<DepartmentResponse>>> getAllDepartments(
            @ParameterObject @ModelAttribute DepartmentSearchRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(departmentMasterService.getAllDepartments(request)));
    }
}