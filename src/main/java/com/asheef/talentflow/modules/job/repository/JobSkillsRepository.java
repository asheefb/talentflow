package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.ai.projection.JobSkillAiContextProjection;
import com.asheef.talentflow.modules.job.entity.JobSkills;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JobSkillsRepository extends JpaRepository<JobSkills, Long> {

    List<JobSkills> findByJob_Id(Long jobId);

    List<JobSkills> findBySkill_Id(Long skillId);

    boolean existsByJob_IdAndSkill_Id(Long jobId, Long skillId);

    @Query("""
            SELECT
                skill.skillName AS skillName,
                js.isMandatory AS isMandatory,
                js.experienceYears AS experienceYears
            FROM JobSkills js
            JOIN js.skill
            WHERE js.job_id =:jobId
            """)
    List<JobSkillAiContextProjection> findSkillsByJobId(@Param("jobId") Long jobId);
}