package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.job.entity.JobMaster;
import com.asheef.talentflow.modules.job.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface JobMasterRepository extends JpaRepository<JobMaster, Long>,
        JpaSpecificationExecutor<JobMaster> {

    List<JobMaster> findByStatus(JobStatus status);

    List<JobMaster> findByRole_Id(Long roleId);

    List<JobMaster> findByDepartment_Id(Long departmentId);
}