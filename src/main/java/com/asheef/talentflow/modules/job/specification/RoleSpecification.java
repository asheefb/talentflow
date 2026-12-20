package com.asheef.talentflow.modules.job.specification;

import com.asheef.talentflow.modules.job.entity.RoleMaster;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class RoleSpecification {

    public static Specification<RoleMaster> filterBy(String roleName, Boolean isActive) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (roleName != null && !roleName.isBlank()) {
                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("roleName")),
                                "%" + roleName.toLowerCase().trim() + "%"
                        )
                );
            }

            if (isActive != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("isActive"),
                                isActive
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}
