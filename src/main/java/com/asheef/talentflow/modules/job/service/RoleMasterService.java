package com.asheef.talentflow.modules.job.service;

import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.repository.LoginUserRepository;
import com.asheef.talentflow.modules.auth.security.CustomUserDetails;
import com.asheef.talentflow.modules.job.dto.RoleRequest;
import com.asheef.talentflow.modules.job.dto.RoleResponse;
import com.asheef.talentflow.modules.job.entity.RoleMaster;
import com.asheef.talentflow.modules.job.repository.RoleMasterRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class RoleMasterService {

    private final RoleMasterRepository roleMasterRepository;

    private final LoginUserRepository loginUserService;

    public RoleMasterService(RoleMasterRepository roleMasterRepository, LoginUserRepository loginUserService) {
        this.roleMasterRepository = roleMasterRepository;
        this.loginUserService = loginUserService;
    }

    public RoleResponse createRole(RoleRequest request) {

        String roleName = request.roleName().trim();
        String roleCode = request.roleCode().trim().toUpperCase();
        String description = request.description() == null ? null : request.description().trim();

        if (roleMasterRepository.existsByRoleCodeIgnoreCase(roleCode)) {
            throw new IllegalArgumentException("Role code already exists");
        }

        if (roleMasterRepository.existsByRoleNameIgnoreCase(roleName)) {
            throw new IllegalArgumentException("Role name already exists");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LoginUser loggedInUser = loginUserService.getReferenceById(userDetails.getId());

        RoleMaster roleMaster = new RoleMaster(roleName, roleCode, description, loggedInUser);
        RoleMaster savedRole = roleMasterRepository.save(roleMaster);

        return new RoleResponse(
                savedRole.getId(),
                savedRole.getRoleName(),
                savedRole.getRoleCode(),
                savedRole.getDescription(),
                savedRole.getIsActive()
        );
    }

    public RoleResponse getRoleById(Long id) {

        RoleMaster roleMaster = roleMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        return new RoleResponse(
                roleMaster.getId(),
                roleMaster.getRoleName(),
                roleMaster.getRoleCode(),
                roleMaster.getDescription(),
                roleMaster.getIsActive()
        );
    }

    public RoleResponse updateRole(Long id, RoleRequest request) {

        RoleMaster roleMaster = roleMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        String roleName = request.roleName().trim();
        String roleCode = request.roleCode().trim().toUpperCase();

        if (!roleMaster.getRoleName().equalsIgnoreCase(roleName)
                && roleMasterRepository.existsByRoleNameIgnoreCase(roleName)) {
            throw new IllegalArgumentException("Role name already exists");
        }

        if (!roleMaster.getRoleCode().equalsIgnoreCase(roleCode)
                && roleMasterRepository.existsByRoleCodeIgnoreCase(roleCode)) {
            throw new IllegalArgumentException("Role code already exists");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserService.getReferenceById(userDetails.getId());

        roleMaster.setRoleName(roleName);
        roleMaster.setRoleCode(roleCode);
        roleMaster.setDescription(request.description().trim());
        roleMaster.setModifiedBy(loggedInUser);

        RoleMaster updatedRole = roleMasterRepository.save(roleMaster);

        return new RoleResponse(
                updatedRole.getId(),
                updatedRole.getRoleName(),
                updatedRole.getRoleCode(),
                updatedRole.getDescription(),
                updatedRole.getIsActive()
        );
    }

    public void updateRoleStatus(Long id, Boolean isActive) {

        RoleMaster roleMaster = roleMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        if (roleMaster.getIsActive().equals(isActive)) {
            throw new IllegalArgumentException(
                    isActive ? "Role is already active" : "Role is already deactivated");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserService.getReferenceById(userDetails.getId());

        roleMaster.setIsActive(isActive);
        roleMaster.setModifiedBy(loggedInUser);

        roleMasterRepository.save(roleMaster);
    }
}
