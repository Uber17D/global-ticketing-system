package com.globalticketing.event.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.globalticketing.event.domain.EventEntity;
import com.globalticketing.event.dto.EventSearchRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public final class EventSpecifications {

    private EventSpecifications() {
    }

    public static Specification<EventEntity> from(EventSearchRequest request) {
        EventSearchRequest normalizedRequest = request.normalized();
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("status"), normalizedRequest.status()));
            if (normalizedRequest.city() != null) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("city")),
                        normalizedRequest.city().toLowerCase(Locale.ROOT)
                ));
            }
            if (normalizedRequest.category() != null) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("category")),
                        normalizedRequest.category().toLowerCase(Locale.ROOT)
                ));
            }
            if (normalizedRequest.startsAfter() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("startsAt"), normalizedRequest.startsAfter()));
            }
            if (normalizedRequest.startsBefore() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("startsAt"), normalizedRequest.startsBefore()));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
