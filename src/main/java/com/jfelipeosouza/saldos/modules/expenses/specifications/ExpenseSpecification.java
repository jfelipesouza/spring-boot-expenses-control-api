package com.jfelipeosouza.saldos.modules.expenses.specifications;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseStatus;
import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseType;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpensesModel;

public final class ExpenseSpecification {

    private ExpenseSpecification() {
    }

    public static Specification<ExpensesModel> forUser(
        UUID userId,
        ExpenseStatus status,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal minValue,
        BigDecimal maxValue,
        String name,
        String description,
        UUID recurrenceId,
        ExpenseType type,
        Boolean paid
    ) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(builder.equal(root.get("user").get("id"), userId));

            if (startDate != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("dueDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("dueDate"), endDate));
            }
            if (minValue != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("numericValue"), minValue));
            }
            if (maxValue != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("numericValue"), maxValue));
            }
            if (name != null && !name.isBlank()) {
                predicates.add(builder.like(
                    builder.lower(root.get("name")),
                    containsPattern(name.toLowerCase(Locale.ROOT)),
                    '\\'
                ));
            }
            if (description != null && !description.isBlank()) {
                predicates.add(builder.like(
                    builder.lower(root.get("description")),
                    containsPattern(description.toLowerCase(Locale.ROOT)),
                    '\\'
                ));
            }
            if (recurrenceId != null) {
                predicates.add(builder.equal(root.get("recurrence").get("id"), recurrenceId));
            }
            if (type == ExpenseType.NORMAL) {
                predicates.add(builder.isNull(root.get("recurrence")));
            } else if (type == ExpenseType.RECURRENT) {
                predicates.add(builder.isNotNull(root.get("recurrence")));
            }
            if (paid != null) {
                predicates.add(paid
                    ? builder.equal(root.get("status"), ExpenseStatus.PAID)
                    : root.get("status").in(ExpenseStatus.PENDING, ExpenseStatus.OVERDUE));
            }
            if (status != null) {
                switch (status) {
                    case PAID, CANCELLED -> predicates.add(builder.equal(root.get("status"), status));
                    case OVERDUE -> predicates.add(builder.or(
                        builder.equal(root.get("status"), ExpenseStatus.OVERDUE),
                        builder.and(
                            builder.equal(root.get("status"), ExpenseStatus.PENDING),
                            builder.lessThan(root.get("dueDate"), LocalDate.now())
                        )
                    ));
                    case PENDING -> predicates.add(builder.and(
                        builder.equal(root.get("status"), ExpenseStatus.PENDING),
                        builder.greaterThanOrEqualTo(root.get("dueDate"), LocalDate.now())
                    ));
                }
            }

            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String containsPattern(String value) {
        return "%" + value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
