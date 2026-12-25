package com.asheef.talentflow.modules.job.service;

import com.asheef.talentflow.common.pagination.PaginationUtils;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.repository.LoginUserRepository;
import com.asheef.talentflow.modules.auth.security.CustomUserDetails;
import com.asheef.talentflow.modules.job.dto.request.DepartmentRequest;
import com.asheef.talentflow.modules.job.dto.response.DepartmentResponse;
import com.asheef.talentflow.modules.job.dto.request.DepartmentSearchRequest;
import com.asheef.talentflow.modules.job.entity.DepartmentMaster;
import com.asheef.talentflow.modules.job.repository.DepartmentMasterRepository;
import com.asheef.talentflow.modules.job.specification.DepartmentSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class DepartmentMasterService {

    private final DepartmentMasterRepository departmentMasterRepository;

    private final LoginUserRepository loginUserRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "departmentName",
            "departmentCode",
            "createdAt",
            "updatedAt"
    );

    public DepartmentMasterService(DepartmentMasterRepository departmentMasterRepository, LoginUserRepository loginUserRepository) {
        this.departmentMasterRepository = departmentMasterRepository;
        this.loginUserRepository = loginUserRepository;
    }

    public DepartmentResponse createDepartment(DepartmentRequest request) {

        String departmentName = request.departmentName().trim();
        String departmentCode = request.departmentCode().trim().toUpperCase();

        if (departmentMasterRepository.existsByDepartmentCodeIgnoreCase(departmentCode)) {
            throw new IllegalArgumentException("Department code already exists");
        }

        if (departmentMasterRepository.existsByDepartmentNameIgnoreCase(departmentName)) {
            throw new IllegalArgumentException("Department name already exists");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserRepository.getReferenceById(userDetails.getId());

        DepartmentMaster departmentMaster =
                new DepartmentMaster(departmentName, departmentCode, request.description().trim(), loggedInUser);

        DepartmentMaster savedDepartment = departmentMasterRepository.save(departmentMaster);

        return mapToResponse(savedDepartment);
    }

    public DepartmentResponse getDepartmentById(Long id) {

        DepartmentMaster department = departmentMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        return mapToResponse(department);
    }

    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {

        DepartmentMaster department = departmentMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        String departmentName = request.departmentName().trim();
        String departmentCode = request.departmentCode().trim().toUpperCase();

        if (!department.getDepartmentName().equalsIgnoreCase(departmentName)
                && departmentMasterRepository.existsByDepartmentNameIgnoreCase(departmentName)) {
            throw new IllegalArgumentException("Department name already exists");
        }

        if (!department.getDepartmentCode().equalsIgnoreCase(departmentCode)
                && departmentMasterRepository.existsByDepartmentCodeIgnoreCase(departmentCode)) {
            throw new IllegalArgumentException("Department code already exists");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserRepository.getReferenceById(userDetails.getId());

        department.setDepartmentName(departmentName);
        department.setDepartmentCode(departmentCode);
        department.setDescription(request.description());
        department.setModifiedBy(loggedInUser);

        DepartmentMaster updatedDepartment = departmentMasterRepository.save(department);

        return mapToResponse(updatedDepartment);
    }

    public void updateDepartmentStatus(Long id, Boolean isActive) {

        DepartmentMaster department = departmentMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        if (department.getIsActive().equals(isActive)) {
            throw new IllegalArgumentException(
                    isActive ? "Department is already active" : "Department is already deactivated");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserRepository.getReferenceById(userDetails.getId());

        department.setIsActive(isActive);
        department.setModifiedBy(loggedInUser);

        departmentMasterRepository.save(department);
    }

    public Page<DepartmentResponse> getAllDepartments(DepartmentSearchRequest request) {

        Pageable pageable = PaginationUtils.createPageable(
                request.getPage(),
                request.getSize(),
                request.getSortBy(),
                request.getDirection(),
                ALLOWED_SORT_FIELDS
        );

        Specification<DepartmentMaster> specification =
                DepartmentSpecification.filterBy(request);

        return departmentMasterRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }

    private DepartmentResponse mapToResponse(DepartmentMaster department) {
        return new DepartmentResponse(
                department.getId(),
                department.getDepartmentName(),
                department.getDepartmentCode(),
                department.getDescription(),
                department.getIsActive()
        );
    }
}
