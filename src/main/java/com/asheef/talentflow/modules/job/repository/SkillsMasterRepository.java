package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.job.entity.SkillsMaster;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillsMasterRepository extends JpaRepository<SkillsMaster, Long> {

    boolean existsBySkillNameIgnoreCase(String skillName);

    boolean existsBySkillCodeIgnoreCase(String skillCode);
}