package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.job.entity.SkillsMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SkillsMasterRepository extends JpaRepository<SkillsMaster, Long>,
        JpaSpecificationExecutor<SkillsMaster> {

    boolean existsBySkillNameIgnoreCase(String skillName);

    boolean existsBySkillCodeIgnoreCase(String skillCode);
}