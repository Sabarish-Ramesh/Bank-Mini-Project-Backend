// specification/AccountSpecification.java
package com.rsdrawz.bankapplication.specification;

import com.rsdrawz.bankapplication.entity.Account;
import org.springframework.data.jpa.domain.Specification;

public class AccountSpecification {
    public static Specification<Account> hasType(String type) {
        return (root, q, cb) -> (type == null || type.isBlank())
                ? cb.conjunction()
                : cb.equal(cb.lower(root.get("accountType")), type.toLowerCase());
    }

    public static Specification<Account> balanceBetween(Double min, Double max) {
        return (root, q, cb) -> {
            if (min == null && max == null) return cb.conjunction();
            if (min == null) return cb.lessThanOrEqualTo(root.get("balance"), max);
            if (max == null) return cb.greaterThanOrEqualTo(root.get("balance"), min);
            return cb.between(root.get("balance"), min, max);
        };
    }
}
