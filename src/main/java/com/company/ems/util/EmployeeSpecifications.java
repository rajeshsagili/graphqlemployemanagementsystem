package com.company.ems.util;

import com.company.ems.dto.EmployeeFilterInput;
import com.company.ems.entity.Employee;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    public static Specification<Employee> from(EmployeeFilterInput filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));

            if (filter == null) {
                return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
            }

            if (StringUtils.hasText(filter.search())) {
                String search = "%" + filter.search().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), search),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), search),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), search),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("employeeCode")), search)
                ));
            }
            if (filter.departmentId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("department").get("id"), filter.departmentId()));
            }
            if (filter.status() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), filter.status()));
            }
            if (filter.minSalary() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("salary"), filter.minSalary()));
            }
            if (filter.maxSalary() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("salary"), filter.maxSalary()));
            }
            if (filter.joinedAfter() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("joiningDate"), filter.joinedAfter()));
            }
            if (filter.joinedBefore() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("joiningDate"), filter.joinedBefore()));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
