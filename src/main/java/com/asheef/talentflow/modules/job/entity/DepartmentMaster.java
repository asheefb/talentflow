package com.asheef.talentflow.modules.job.entity;

import com.asheef.talentflow.modules.auth.entity.LoginUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "department_master")
@Getter
@Setter
@NoArgsConstructor
public class DepartmentMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "department_name", nullable = false, length = 150, unique = true)
    private String departmentName;

    @Column(name = "department_code", nullable = false, length = 50, unique = true)
    private String departmentCode;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Boolean isActive = true;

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

    public DepartmentMaster(String departmentName, String departmentCode, String description, LoginUser createdBy) {
        this.departmentName = departmentName;
        this.departmentCode = departmentCode;
        this.description = description;
        this.createdBy = createdBy;
    }
}