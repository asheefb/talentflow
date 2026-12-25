package com.asheef.talentflow.modules.job.service;

import com.asheef.talentflow.common.pagination.PaginationUtils;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.repository.LoginUserRepository;
import com.asheef.talentflow.modules.auth.security.CustomUserDetails;
import com.asheef.talentflow.modules.job.dto.request.SkillRequest;
import com.asheef.talentflow.modules.job.dto.response.SkillResponse;
import com.asheef.talentflow.modules.job.dto.request.SkillsSearchRequest;
import com.asheef.talentflow.modules.job.entity.SkillsMaster;
import com.asheef.talentflow.modules.job.repository.SkillsMasterRepository;
import com.asheef.talentflow.modules.job.specification.SkillsSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class SkillsMasterService {

    private final SkillsMasterRepository skillsMasterRepository;
    private final LoginUserRepository loginUserRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "skillName",
            "skillCode",
            "category",
            "createdAt",
            "updatedAt"
    );

    public SkillResponse createSkill(SkillRequest request) {

        String skillName = request.skillName().trim();
        String skillCode = request.skillCode().trim().toUpperCase();

        if (skillsMasterRepository.existsBySkillCodeIgnoreCase(skillCode)) {
            throw new IllegalArgumentException("Skill code already exists");
        }

        if (skillsMasterRepository.existsBySkillNameIgnoreCase(skillName)) {
            throw new IllegalArgumentException("Skill name already exists");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserRepository.getReferenceById(userDetails.getId());

        SkillsMaster skill = new SkillsMaster(skillName, skillCode, request.category().trim(), loggedInUser);

        SkillsMaster savedSkill = skillsMasterRepository.save(skill);

        return mapToResponse(savedSkill);
    }

    public SkillResponse getSkillById(Long id) {

        SkillsMaster skill = skillsMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Skill not found"));

        return mapToResponse(skill);
    }

    public SkillResponse updateSkill(Long id, SkillRequest request) {

        SkillsMaster skill = skillsMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Skill not found"));

        String skillName = request.skillName().trim();
        String skillCode = request.skillCode().trim().toUpperCase();

        if (!skill.getSkillName().equalsIgnoreCase(skillName)
                && skillsMasterRepository.existsBySkillNameIgnoreCase(skillName)) {
            throw new IllegalArgumentException("Skill name already exists");
        }

        if (!skill.getSkillCode().equalsIgnoreCase(skillCode)
                && skillsMasterRepository.existsBySkillCodeIgnoreCase(skillCode)) {
            throw new IllegalArgumentException("Skill code already exists");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserRepository.getReferenceById(userDetails.getId());

        skill.setSkillName(skillName);
        skill.setSkillCode(skillCode);
        skill.setCategory(request.category());
        skill.setModifiedBy(loggedInUser);

        SkillsMaster updatedSkill = skillsMasterRepository.save(skill);

        return mapToResponse(updatedSkill);
    }

    public SkillResponse updateSkillStatus(Long id, Boolean isActive) {

        SkillsMaster skill = skillsMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Skill not found"));

        if (skill.getIsActive().equals(isActive)) {
            throw new IllegalArgumentException("Skill already has the requested status");
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LoginUser loggedInUser = loginUserRepository.getReferenceById(userDetails.getId());

        skill.setIsActive(isActive);
        skill.setModifiedBy(loggedInUser);

        SkillsMaster updatedSkill = skillsMasterRepository.save(skill);

        return mapToResponse(updatedSkill);
    }

    public Page<SkillResponse> getAllSkills(SkillsSearchRequest request) {

        Pageable pageable = PaginationUtils.createPageable(
                request.getPage(),
                request.getSize(),
                request.getSortBy(),
                request.getDirection(),
                ALLOWED_SORT_FIELDS
        );

        Specification<SkillsMaster> specification =
                SkillsSpecification.filterBy(request);

        return skillsMasterRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }

    private SkillResponse mapToResponse(SkillsMaster skill) {
        return new SkillResponse(
                skill.getId(),
                skill.getSkillName(),
                skill.getSkillCode(),
                skill.getCategory(),
                skill.getIsActive()
        );
    }
}