package com.asheef.talentflow.modules.job.service;

import com.asheef.talentflow.modules.job.dto.request.JobSkillRequest;
import com.asheef.talentflow.modules.job.dto.response.JobSkillResponse;
import com.asheef.talentflow.modules.job.entity.JobMaster;
import com.asheef.talentflow.modules.job.entity.JobSkills;
import com.asheef.talentflow.modules.job.entity.SkillsMaster;
import com.asheef.talentflow.modules.job.enums.JobStatus;
import com.asheef.talentflow.modules.job.repository.JobMasterRepository;
import com.asheef.talentflow.modules.job.repository.JobSkillsRepository;
import com.asheef.talentflow.modules.job.repository.SkillsMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobSkillsService {

    private final JobSkillsRepository jobSkillsRepository;
    private final JobMasterRepository jobMasterRepository;
    private final SkillsMasterRepository skillsMasterRepository;

    public JobSkillResponse addSkillToJob(Long jobId, JobSkillRequest request) {

        JobMaster job = jobMasterRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        if (job.getStatus() != JobStatus.DRAFT) {
            throw new IllegalArgumentException("Skills can only be added to draft jobs");
        }

        SkillsMaster skill = skillsMasterRepository.findById(request.skillId())
                .orElseThrow(() -> new IllegalArgumentException("Skill not found"));

        if (!skill.getIsActive()) {
            throw new IllegalArgumentException("Selected skill is inactive");
        }

        if (jobSkillsRepository.existsByJob_IdAndSkill_Id(jobId, request.skillId())) {
            throw new IllegalArgumentException("This skill is already mapped to the job");
        }

        JobSkills jobSkill = new JobSkills();

        jobSkill.setJob(job);
        jobSkill.setSkill(skill);
        jobSkill.setIsMandatory(request.isMandatory());
        jobSkill.setExperienceYears(request.experienceYears());

        JobSkills savedJobSkill = jobSkillsRepository.save(jobSkill);

        return new JobSkillResponse(
                savedJobSkill.getId(), job.getId(),
                skill.getId(), skill.getSkillName(),
                savedJobSkill.getIsMandatory(), savedJobSkill.getExperienceYears()
        );
    }

    public List<JobSkillResponse> getJobSkills(Long jobId) {

        JobMaster job = jobMasterRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        return jobSkillsRepository.findByJob_Id(jobId)
                .stream().map(jobSkill -> new JobSkillResponse(
                        jobSkill.getId(),
                        job.getId(),
                        jobSkill.getSkill().getId(), jobSkill.getSkill().getSkillName(),
                        jobSkill.getIsMandatory(), jobSkill.getExperienceYears()
                )).toList();
    }

    public JobSkillResponse updateJobSkill(Long jobId, Long jobSkillId, JobSkillRequest request) {

        JobMaster job = jobMasterRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        if (job.getStatus() != JobStatus.DRAFT) {
            throw new IllegalArgumentException("Skills can only be modified for draft jobs");
        }

        JobSkills jobSkill = jobSkillsRepository.findById(jobSkillId)
                .orElseThrow(() -> new IllegalArgumentException("Job skill mapping not found"));

        if (!jobSkill.getJob().getId().equals(jobId)) {
            throw new IllegalArgumentException("This skill mapping does not belong to the specified job");
        }

        SkillsMaster skill = skillsMasterRepository.findById(request.skillId())
                .orElseThrow(() -> new IllegalArgumentException("Skill not found"));

        if (!skill.getIsActive()) {
            throw new IllegalArgumentException("Selected skill is inactive");
        }

        jobSkill.setSkill(skill);
        jobSkill.setIsMandatory(request.isMandatory());
        jobSkill.setExperienceYears(request.experienceYears());

        JobSkills updatedJobSkill = jobSkillsRepository.save(jobSkill);

        return new JobSkillResponse(
                updatedJobSkill.getId(), job.getId(),
                skill.getId(), skill.getSkillName(),
                updatedJobSkill.getIsMandatory(), updatedJobSkill.getExperienceYears()
        );
    }

    public void removeSkillFromJob(Long jobId, Long jobSkillId) {

        JobMaster job = jobMasterRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        if (job.getStatus() != JobStatus.DRAFT) {
            throw new IllegalArgumentException("Skills can only be removed from draft jobs");
        }

        JobSkills jobSkill = jobSkillsRepository.findById(jobSkillId)
                .orElseThrow(() -> new IllegalArgumentException("Job skill mapping not found"));

        if (!jobSkill.getJob().getId().equals(jobId)) {
            throw new IllegalArgumentException("This skill mapping does not belong to the specified job");
        }

        jobSkillsRepository.delete(jobSkill);
    }

}