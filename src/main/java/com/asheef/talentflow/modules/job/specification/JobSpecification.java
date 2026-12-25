package com.asheef.talentflow.modules.job.specification;

import com.asheef.talentflow.modules.job.dto.request.JobSearchRequest;
import com.asheef.talentflow.modules.job.entity.JobMaster;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class JobSpecification {

    public static Specification<JobMaster> filterBy(JobSearchRequest request) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (request.getRoles() != null && !request.getRoles().isEmpty()) {
                predicates.add(root.get("role").get("id").in(request.getRoles()));
            }

            if (request.getDepartment() != null && !request.getDepartment().isEmpty())
                predicates.add(root.get("department").get("id").in(request.getDepartment()));

            if (request.getLocation() != null) {
                String location = request.getLocation().trim();
                if (!location.isBlank())
                    predicates.add(
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("location")), "%" + location + "%"));
            }

            if (request.getEmploymentTypes() != null && !request.getEmploymentTypes().isEmpty()) {
                predicates.add(root.get("employmentType").in(request.getEmploymentTypes()));
            }

            if (request.getJobStatuses() != null && !request.getJobStatuses().isEmpty())
                predicates.add(root.get("status").in(request.getJobStatuses()));

            if (request.getExperienceMin() != null) {
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.isNull(root.get("experienceMax")),
                        criteriaBuilder.greaterThanOrEqualTo(root.get("experienceMax"), request.getExperienceMin())
                ));
            }

            if (request.getExperienceMax() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("experienceMin"), request.getExperienceMax()));
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}
