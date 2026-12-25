package com.asheef.talentflow.modules.job.service;

import com.asheef.talentflow.common.pagination.PaginationUtils;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.repository.LoginUserRepository;
import com.asheef.talentflow.modules.auth.security.CustomUserDetails;
import com.asheef.talentflow.modules.job.dto.request.JobMasterRequest;
import com.asheef.talentflow.modules.job.dto.response.JobMasterResponse;
import com.asheef.talentflow.modules.job.dto.request.JobSearchRequest;
import com.asheef.talentflow.modules.job.entity.DepartmentMaster;
import com.asheef.talentflow.modules.job.entity.JobMaster;
import com.asheef.talentflow.modules.job.entity.RoleMaster;
import com.asheef.talentflow.modules.job.enums.JobStatus;
import com.asheef.talentflow.modules.job.repository.DepartmentMasterRepository;
import com.asheef.talentflow.modules.job.repository.JobMasterRepository;
import com.asheef.talentflow.modules.job.repository.RoleMasterRepository;
import com.asheef.talentflow.modules.job.specification.JobSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class JobMasterService {

    private final RoleMasterRepository roleMasterRepository;
    private final DepartmentMasterRepository departmentMasterRepository;
    private final LoginUserRepository loginUserRepository;
    private final JobMasterRepository jobMasterRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "createdAt",
            "updatedAt",
            "location",
            "experienceMin",
            "experienceMax",
            "status",
            "employmentType"
    );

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

        return mapToResponse(savedJob);
    }

    public JobMasterResponse getJobById(Long id) {

        JobMaster job = jobMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        return mapToResponse(job);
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

        return mapToResponse(updatedJob);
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

        return mapToResponse(updatedJob);
    }

    public Page<JobMasterResponse> getAllJobs(JobSearchRequest request) {
        Pageable pageable = PaginationUtils.createPageable(
                request.getPage(), request.getSize(),
                request.getSortBy(), request.getDirection(),
                ALLOWED_SORT_FIELDS
        );

        Specification<JobMaster> specification = JobSpecification.filterBy(request);

        return jobMasterRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }

    private JobMasterResponse mapToResponse(JobMaster jobMaster) {
        return new JobMasterResponse(
                jobMaster.getId(), jobMaster.getRole().getId(), jobMaster.getRole().getRoleName(),
                jobMaster.getDepartment().getId(), jobMaster.getDepartment().getDepartmentName(),
                jobMaster.getDescription(), jobMaster.getResponsibilities(), jobMaster.getRequirements(),
                jobMaster.getExperienceMin(), jobMaster.getExperienceMax(),
                jobMaster.getEmploymentType(), jobMaster.getLocation(), jobMaster.getStatus()
        );
    }
}
