package com.globalticketing.event.dto;

import org.springframework.data.domain.Sort;

public enum EventSort {
    STARTS_AT_ASC,
    STARTS_AT_DESC,
    NAME_ASC,
    NAME_DESC;

    public Sort toSort() {
        return switch (this) {
            case STARTS_AT_ASC -> Sort.by(Sort.Direction.ASC, "startsAt");
            case STARTS_AT_DESC -> Sort.by(Sort.Direction.DESC, "startsAt");
            case NAME_ASC -> Sort.by(Sort.Direction.ASC, "name");
            case NAME_DESC -> Sort.by(Sort.Direction.DESC, "name");
        };
    }
}
