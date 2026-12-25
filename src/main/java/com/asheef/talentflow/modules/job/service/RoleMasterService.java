package com.asheef.talentflow.modules.job.service;

import com.asheef.talentflow.common.pagination.PaginationUtils;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.repository.LoginUserRepository;
import com.asheef.talentflow.modules.auth.security.CustomUserDetails;
import com.asheef.talentflow.modules.job.dto.request.RoleRequest;
import com.asheef.talentflow.modules.job.dto.response.RoleResponse;
import com.asheef.talentflow.modules.job.dto.request.RoleSearchRequest;
import com.asheef.talentflow.modules.job.entity.RoleMaster;
import com.asheef.talentflow.modules.job.repository.RoleMasterRepository;
import com.asheef.talentflow.modules.job.specification.RoleSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleMasterService {

    private final RoleMasterRepository roleMasterRepository;

    private final LoginUserRepository loginUserService;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "roleName", "roleCode", "createdAt", "updatedAt");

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

        return mapToResponse(savedRole);
    }

    public RoleResponse getRoleById(Long id) {

        RoleMaster roleMaster = roleMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        return mapToResponse(roleMaster);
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

        return mapToResponse(updatedRole);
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

    public Page<RoleResponse> getAllRoles(RoleSearchRequest request) {
        Pageable pageable = PaginationUtils.createPageable(
                request.getPage(), request.getSize(),
                request.getSortBy(), request.getDirection(),
                ALLOWED_SORT_FIELDS
        );

        Specification<RoleMaster> specification =
                RoleSpecification.filterBy(request.getRoleName(), request.getIsActive());

        return roleMasterRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }


    private RoleResponse mapToResponse(RoleMaster roleMaster) {
        return new RoleResponse(
                roleMaster.getId(),
                roleMaster.getRoleName(),
                roleMaster.getRoleCode(),
                roleMaster.getDescription(),
                roleMaster.getIsActive()
        );
    }
}
