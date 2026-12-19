package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.job.entity.JobSkills;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobSkillsRepository extends JpaRepository<JobSkills, Long> {

    List<JobSkills> findByJob_Id(Long jobId);

    List<JobSkills> findBySkill_Id(Long skillId);

    boolean existsByJob_IdAndSkill_Id(Long jobId, Long skillId);
}