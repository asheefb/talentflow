package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.job.entity.RoleMaster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RoleMasterRepository extends
        JpaRepository<RoleMaster, Long>,
        JpaSpecificationExecutor<RoleMaster> {

    boolean existsByRoleNameIgnoreCase(String roleName);

    boolean existsByRoleCodeIgnoreCase(String roleCode);

    Page<RoleMaster> findAll(Pageable pageable);
}