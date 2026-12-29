package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.ai.projection.JobAiContextProjection;
import com.asheef.talentflow.modules.job.entity.JobMaster;
import com.asheef.talentflow.modules.job.enums.JobStatus;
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
                jd.id as jobId,
                role.roleName as roleName,
                dep.departmentName as departmentName,
                jd.experienceMin as experienceMin,
                jd.experienceMax as experienceMax,
                jd.employmentType as employmentType,
                jd.location as location,
                jd.description as description,
                jd.responsibilities as responsibilities,
                jd.requirements as requirements
            FROM JobMaster jd
            JOIN RoleMaster role on role.id = jd.role_id
            INNER JOIN DepartmentMaster dep on dep.id = jd.department_id
            WHERE jd.id =:jonId
            """)
    Optional<JobAiContextProjection> findJobDetailsById(Long jobId);
}