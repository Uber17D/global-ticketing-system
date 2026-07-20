package com.globalticketing.event.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public record EventPageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {

    public EventPageResponse {
        content = List.copyOf(content);
    }

    public static <T> EventPageResponse<T> from(Page<T> page) {
        return new EventPageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
