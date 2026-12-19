package com.asheef.talentflow.modules.job.entity;

import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.job.enums.EmploymentType;
import com.asheef.talentflow.modules.job.enums.JobStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_master")
@Getter
@Setter
@NoArgsConstructor
public class JobMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private RoleMaster role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private DepartmentMaster department;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String responsibilities;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(name = "experience_min", nullable = false)
    private Integer experienceMin = 0;

    @Column(name = "experience_max")
    private Integer experienceMax;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 50)
    private EmploymentType employmentType;

    @Column(length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private JobStatus status = JobStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private LoginUser createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modified_by")
    private LoginUser modifiedBy;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;


    public JobMaster(RoleMaster role, DepartmentMaster department, String description, String responsibilities, String requirements, Integer experienceMin, Integer experienceMax, EmploymentType employmentType, String location, JobStatus status, LoginUser createdBy) {
        this.role = role;
        this.department = department;
        this.description = description.trim();
        this.responsibilities = responsibilities.trim();
        this.requirements = requirements.trim();
        this.experienceMin = experienceMin;
        this.experienceMax = experienceMax;
        this.employmentType = employmentType;
        this.location = location.trim();
        this.status = status;
        this.createdBy = createdBy;
    }
}