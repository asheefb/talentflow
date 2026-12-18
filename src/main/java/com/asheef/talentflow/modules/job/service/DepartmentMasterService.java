package com.asheef.talentflow.modules.job.service;

import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.repository.LoginUserRepository;
import com.asheef.talentflow.modules.auth.security.CustomUserDetails;
import com.asheef.talentflow.modules.job.dto.DepartmentRequest;
import com.asheef.talentflow.modules.job.dto.DepartmentResponse;
import com.asheef.talentflow.modules.job.entity.DepartmentMaster;
import com.asheef.talentflow.modules.job.repository.DepartmentMasterRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class DepartmentMasterService {

    private final DepartmentMasterRepository departmentMasterRepository;

    private final LoginUserRepository loginUserRepository;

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

        return new DepartmentResponse(
                savedDepartment.getId(),
                savedDepartment.getDepartmentName(),
                savedDepartment.getDepartmentCode(),
                savedDepartment.getDescription(),
                savedDepartment.getIsActive()
        );
    }

    public DepartmentResponse getDepartmentById(Long id) {

        DepartmentMaster department = departmentMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        return new DepartmentResponse(
                department.getId(),
                department.getDepartmentName(),
                department.getDepartmentCode(),
                department.getDescription(),
                department.getIsActive()
        );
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

        return new DepartmentResponse(
                updatedDepartment.getId(),
                updatedDepartment.getDepartmentName(),
                updatedDepartment.getDepartmentCode(),
                updatedDepartment.getDescription(),
                updatedDepartment.getIsActive()
        );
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
}
