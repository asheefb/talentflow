package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.job.entity.JobSkills;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobSkillsRepository extends JpaRepository<JobSkills, Long> {

    List<JobSkills> findByJobId(Long jobId);

    List<JobSkills> findBySkillId(Long skillId);
}