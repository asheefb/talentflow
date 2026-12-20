package com.asheef.talentflow.modules.job.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.job.dto.RoleRequest;
import com.asheef.talentflow.modules.job.dto.RoleResponse;
import com.asheef.talentflow.modules.job.dto.RoleSearchRequest;
import com.asheef.talentflow.modules.job.service.RoleMasterService;
import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
public class RoleMasterController {

    private final RoleMasterService roleMasterService;

    public RoleMasterController(RoleMasterService roleMasterService) {
        this.roleMasterService = roleMasterService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(@Valid @RequestBody RoleRequest request) {

        RoleResponse response = roleMasterService.createRole(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ApiResponse<RoleResponse> getRoleById(@PathVariable Long id) {

        RoleResponse response = roleMasterService.getRoleById(id);

        return ApiResponse.ok(response);
    }

    @PutMapping("/{id}")
    public ApiResponse<RoleResponse> updateRole(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {

        RoleResponse response = roleMasterService.updateRole(id, request);

        return ApiResponse.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<String> updateRoleStatus(@PathVariable Long id, @RequestParam Boolean isActive) {

        roleMasterService.updateRoleStatus(id, isActive);

        return ApiResponse.ok(isActive ? "Role activated successfully" : "Role deactivated successfully");
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<RoleResponse>>> getAllRoles(
            @ParameterObject @ModelAttribute RoleSearchRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(roleMasterService.getAllRoles(request)));
    }
}
