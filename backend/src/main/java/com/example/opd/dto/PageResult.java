package com.example.opd.dto;

import org.springframework.data.domain.Page;
import java.util.List;

// Returns one page of records with simple navigation counts.
public record PageResult<T>(List<T> content, int page, int totalPages, long totalElements) {
    // Converts a JPA page into the API response.
    public static <T> PageResult<T> from(Page<T> result) {
        return new PageResult<>(result.getContent(), result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }
}
