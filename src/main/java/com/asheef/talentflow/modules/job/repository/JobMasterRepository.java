package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.job.entity.JobMaster;
import com.asheef.talentflow.modules.job.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobMasterRepository extends JpaRepository<JobMaster, Long> {

    List<JobMaster> findByStatus(JobStatus status);

    List<JobMaster> findByRole_Id(Long roleId);

    List<JobMaster> findByDepartment_Id(Long departmentId);
}