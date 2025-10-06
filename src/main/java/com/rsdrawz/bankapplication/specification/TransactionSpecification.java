// specification/TransactionSpecification.java
package com.rsdrawz.bankapplication.specification;

import com.rsdrawz.bankapplication.entity.Transaction;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class TransactionSpecification {
    public static Specification<Transaction> hasType(String type) {
        return (root, q, cb) -> (type == null || type.isBlank())
                ? cb.conjunction()
                : cb.equal(cb.lower(root.get("type")), type.toLowerCase());
    }

    public static Specification<Transaction> amountBetween(Double min, Double max) {
        return (root, q, cb) -> {
            if (min == null && max == null) return cb.conjunction();
            if (min == null) return cb.lessThanOrEqualTo(root.get("amount"), max);
            if (max == null) return cb.greaterThanOrEqualTo(root.get("amount"), min);
            return cb.between(root.get("amount"), min, max);
        };
    }

    public static Specification<Transaction> dateBetween(LocalDateTime start, LocalDateTime end) {
        return (root, q, cb) -> {
            if (start == null && end == null) return cb.conjunction();
            if (start == null) return cb.lessThanOrEqualTo(root.get("timestamp"), end);
            if (end == null) return cb.greaterThanOrEqualTo(root.get("timestamp"), start);
            return cb.between(root.get("timestamp"), start, end);
        };
    }
}
