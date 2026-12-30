package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.ai.projection.JobAiContextProjection;
import com.asheef.talentflow.modules.job.entity.JobMaster;
import com.asheef.talentflow.modules.job.enums.JobStatus;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface JobMasterRepository extends JpaRepository<JobMaster, Long>,
        JpaSpecificationExecutor<JobMaster> {

    List<JobMaster> findByStatus(JobStatus status);

    List<JobMaster> findByRole_Id(Long roleId);

    List<JobMaster> findByDepartment_Id(Long departmentId);

    @Query("""
            SELECT
                jd.id AS jobId,
                role.roleName AS roleName,
                dep.departmentName AS departmentName,
                jd.experienceMin AS experienceMin,
                jd.experienceMax AS experienceMax,
                jd.employmentType AS employmentType,
                jd.location AS location,
                jd.description AS description,
                jd.responsibilities AS responsibilities,
                jd.requirements AS requirements
            FROM JobMaster jd
            JOIN jd.role role
            JOIN jd.department dep
            WHERE jd.id = :jobId
            """)
    Optional<JobAiContextProjection> findJobDetailsById(@Param("jobId") Long jobId);
}