package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.job.entity.RoleMaster;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleMasterRepository extends JpaRepository<RoleMaster, Long> {

    boolean existsByRoleNameIgnoreCase(String roleName);

    boolean existsByRoleCodeIgnoreCase(String roleCode);
}