package com.asheef.talentflow.modules.job.specification;

import com.asheef.talentflow.modules.job.entity.DepartmentMaster;
import com.asheef.talentflow.modules.job.dto.request.DepartmentSearchRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class DepartmentSpecification {

    public static Specification<DepartmentMaster> filterBy(DepartmentSearchRequest request) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (request.getDepartmentName() != null && !request.getDepartmentName().isBlank()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("departmentName")),
                        "%" + request.getDepartmentName().trim().toLowerCase() + "%"));
            }

            if (request.getIsActive() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), request.getIsActive()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}