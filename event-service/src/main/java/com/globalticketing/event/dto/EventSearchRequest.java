package com.globalticketing.event.dto;

import java.time.Instant;

import com.globalticketing.event.domain.EventStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public record EventSearchRequest(
        String city,
        String category,
        EventStatus status,
        Instant startsAfter,
        Instant startsBefore,
        @Min(0) Integer page,
        @Min(1) @Max(100) Integer size,
        EventSort sort
) {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 25;
    private static final EventSort DEFAULT_SORT = EventSort.STARTS_AT_ASC;

    public EventSearchRequest normalized() {
        return new EventSearchRequest(
                normalize(city),
                normalize(category),
                status == null ? EventStatus.SCHEDULED : status,
                startsAfter,
                startsBefore,
                page == null ? DEFAULT_PAGE : page,
                size == null ? DEFAULT_SIZE : size,
                sort == null ? DEFAULT_SORT : sort
        );
    }

    public Pageable toPageable() {
        EventSearchRequest normalized = normalized();
        return PageRequest.of(normalized.page(), normalized.size(), normalized.sort().toSort());
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
