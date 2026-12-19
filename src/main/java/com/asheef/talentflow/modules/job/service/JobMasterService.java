package com.asheef.talentflow.modules.job.service;

import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.repository.LoginUserRepository;
import com.asheef.talentflow.modules.auth.security.CustomUserDetails;
import com.asheef.talentflow.modules.job.dto.JobMasterRequest;
import com.asheef.talentflow.modules.job.dto.JobMasterResponse;
import com.asheef.talentflow.modules.job.entity.DepartmentMaster;
import com.asheef.talentflow.modules.job.entity.JobMaster;
import com.asheef.talentflow.modules.job.entity.RoleMaster;
import com.asheef.talentflow.modules.job.enums.JobStatus;
import com.asheef.talentflow.modules.job.repository.DepartmentMasterRepository;
import com.asheef.talentflow.modules.job.repository.JobMasterRepository;
import com.asheef.talentflow.modules.job.repository.RoleMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobMasterService {

    private final RoleMasterRepository roleMasterRepository;
    private final DepartmentMasterRepository departmentMasterRepository;
    private final LoginUserRepository loginUserRepository;
    private final JobMasterRepository jobMasterRepository;

    public JobMasterResponse createJob(JobMasterRequest request) {

        if (request.experienceMax() != null && request.experienceMax() < request.experienceMin()) {
            throw new IllegalArgumentException(
                    "Maximum experience cannot be less than minimum experience");
        }

        RoleMaster role = roleMasterRepository.findById(request.roleId())
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        if (!role.getIsActive()) {
            throw new IllegalArgumentException("Selected role is inactive");
        }

        DepartmentMaster department = departmentMasterRepository.findById(request.departmentId())
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        if (!department.getIsActive()) {
            throw new IllegalArgumentException("Selected department is inactive");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserRepository.getReferenceById(userDetails.getId());

        JobMaster job = new JobMaster(
                role, department, request.description().trim(),
                request.responsibilities().trim(), request.requirements().trim(),
                request.experienceMin(), request.experienceMax(),
                request.employmentType(), request.location(), JobStatus.DRAFT, loggedInUser
        );
        JobMaster savedJob = jobMasterRepository.save(job);

        return new JobMasterResponse(
                savedJob.getId(), role.getId(), role.getRoleName(),
                department.getId(), department.getDepartmentName(),
                savedJob.getDescription(), savedJob.getResponsibilities(), savedJob.getRequirements(),
                savedJob.getExperienceMin(), savedJob.getExperienceMax(),
                savedJob.getEmploymentType(), savedJob.getLocation(), savedJob.getStatus()
        );
    }

    public JobMasterResponse getJobById(Long id) {

        JobMaster job = jobMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        return new JobMasterResponse(
                job.getId(), job.getRole().getId(), job.getRole().getRoleName(),
                job.getDepartment().getId(), job.getDepartment().getDepartmentName(),
                job.getDescription(), job.getResponsibilities(), job.getRequirements(),
                job.getExperienceMin(), job.getExperienceMax(),
                job.getEmploymentType(), job.getLocation(), job.getStatus()
        );
    }

    public JobMasterResponse updateJob(Long id, JobMasterRequest request) {

        JobMaster job = jobMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        if (request.experienceMax() != null && request.experienceMax() < request.experienceMin()) {
            throw new IllegalArgumentException(
                    "Maximum experience cannot be less than minimum experience");
        }

        RoleMaster role = roleMasterRepository.findById(request.roleId())
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        if (!role.getIsActive()) {
            throw new IllegalArgumentException("Selected role is inactive");
        }

        DepartmentMaster department = departmentMasterRepository.findById(request.departmentId())
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        if (!department.getIsActive()) {
            throw new IllegalArgumentException("Selected department is inactive");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserRepository.getReferenceById(userDetails.getId());

        job.setRole(role);
        job.setDepartment(department);
        job.setDescription(request.description().trim());
        job.setResponsibilities(request.responsibilities().trim());
        job.setRequirements(request.requirements().trim());
        job.setExperienceMin(request.experienceMin());
        job.setExperienceMax(request.experienceMax());
        job.setEmploymentType(request.employmentType());
        job.setLocation(request.location());
        job.setModifiedBy(loggedInUser);

        JobMaster updatedJob = jobMasterRepository.save(job);

        return new JobMasterResponse(
                updatedJob.getId(), role.getId(), role.getRoleName(),
                department.getId(), department.getDepartmentName(),
                updatedJob.getDescription(), updatedJob.getResponsibilities(), updatedJob.getRequirements(),
                updatedJob.getExperienceMin(), updatedJob.getExperienceMax(),
                updatedJob.getEmploymentType(), updatedJob.getLocation(), updatedJob.getStatus()
        );
    }

    public JobMasterResponse updateJobStatus(Long id, JobStatus newStatus) {

        JobMaster job = jobMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        JobStatus currentStatus = job.getStatus();

        boolean isValidTransition =
                switch (currentStatus) {
                    case DRAFT, PAUSED -> newStatus == JobStatus.PUBLISHED || newStatus == JobStatus.CANCELLED;

                    case PUBLISHED -> newStatus == JobStatus.PAUSED || newStatus == JobStatus.CLOSED
                            || newStatus == JobStatus.CANCELLED;

                    case CLOSED, CANCELLED -> false;
                };

        if (!isValidTransition) {
            throw new IllegalArgumentException(
                    "Invalid job status transition: " + currentStatus + " -> " + newStatus);
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserRepository.getReferenceById(userDetails.getId());

        job.setStatus(newStatus);
        job.setModifiedBy(loggedInUser);

        JobMaster updatedJob = jobMasterRepository.save(job);

        return new JobMasterResponse(
                updatedJob.getId(), updatedJob.getRole().getId(), updatedJob.getRole().getRoleName(),
                updatedJob.getDepartment().getId(), updatedJob.getDepartment().getDepartmentName(),
                updatedJob.getDescription(), updatedJob.getResponsibilities(), updatedJob.getRequirements(),
                updatedJob.getExperienceMin(), updatedJob.getExperienceMax(),
                updatedJob.getEmploymentType(), updatedJob.getLocation(), updatedJob.getStatus()
        );
    }
}
