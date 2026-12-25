package com.asheef.talentflow.modules.job.specification;

import com.asheef.talentflow.modules.job.dto.request.SkillsSearchRequest;
import com.asheef.talentflow.modules.job.entity.SkillsMaster;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class SkillsSpecification {

    public static Specification<SkillsMaster> filterBy(SkillsSearchRequest request) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (request.getSkillName() != null && !request.getSkillName().isBlank()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("skillName")),
                        "%" + request.getSkillName().trim().toLowerCase() + "%"));
            }

            if (request.getCategory() != null && !request.getCategory().isBlank()) {
                predicates.add(
                        criteriaBuilder.equal(criteriaBuilder.lower(root.get("category")),
                                request.getCategory().trim().toLowerCase()));
            }

            if (request.getIsActive() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), request.getIsActive()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}