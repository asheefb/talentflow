package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.job.entity.DepartmentMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DepartmentMasterRepository extends JpaRepository<DepartmentMaster, Long>,
        JpaSpecificationExecutor<DepartmentMaster> {

    boolean existsByDepartmentNameIgnoreCase(String departmentName);

    boolean existsByDepartmentCodeIgnoreCase(String departmentCode);
}