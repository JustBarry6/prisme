package com.prisme.claims.application;

import com.prisme.claims.domain.Claim;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builds a JPA specification from the search criteria. Each filter is added only when it is set.
 */
final class ClaimSpecifications {

    private static final String STATUS = "status";
    private static final String TYPE = "type";
    private static final String SUBMITTED_AT = "submittedAt";
    private static final String CLAIMED_AMOUNT = "claimedAmount";
    private static final String AMOUNT = "amount";

    private ClaimSpecifications() {}

    static Specification<Claim> matching(ClaimSearchCriteria criteria) {
        List<Specification<Claim>> filters = new ArrayList<>();
        if (criteria.status() != null) {
            filters.add((root, query, cb) -> cb.equal(root.get(STATUS), criteria.status()));
        }
        if (criteria.type() != null) {
            filters.add((root, query, cb) -> cb.equal(root.get(TYPE), criteria.type()));
        }
        if (criteria.submittedFrom() != null) {
            var from = criteria.submittedFrom().atStartOfDay().toInstant(ZoneOffset.UTC);
            filters.add((root, query, cb) -> cb.greaterThanOrEqualTo(root.get(SUBMITTED_AT), from));
        }
        if (criteria.submittedTo() != null) {
            var toExclusive = criteria.submittedTo().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
            filters.add((root, query, cb) -> cb.lessThan(root.get(SUBMITTED_AT), toExclusive));
        }
        if (criteria.minAmount() != null) {
            filters.add((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get(CLAIMED_AMOUNT).get(AMOUNT), criteria.minAmount()));
        }
        if (criteria.maxAmount() != null) {
            filters.add((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get(CLAIMED_AMOUNT).get(AMOUNT), criteria.maxAmount()));
        }
        return Specification.allOf(filters);
    }
}
