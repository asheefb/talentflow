package com.asheef.talentflow.common.pagination;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public class PaginationUtils {
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final Sort.Direction DEFAULT_DIRECTION = Sort.Direction.DESC;

    private PaginationUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static Pageable createPageable(
            Integer page, Integer size,
            String sortBy, String direction,
            Set<String> allowedSortFields
    ) {

        int pageNumber = page == null ? DEFAULT_PAGE : page;
        int pageSize = size == null ? DEFAULT_SIZE : size;

        Sort.Direction sortDirection = direction == null
                ? DEFAULT_DIRECTION
                : Sort.Direction.fromString(direction);

        String sortField = (sortBy == null || sortBy.isBlank())
                ? DEFAULT_SORT_BY
                : sortBy.trim();

        if (pageNumber < 1) {
            throw new IllegalArgumentException("Page number must be at least 1");
        }

        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }

        if (allowedSortFields == null || allowedSortFields.isEmpty()) {
            throw new IllegalArgumentException("Allowed sort fields must be configured");
        }

        if (!allowedSortFields.contains(sortField)) {
            throw new IllegalArgumentException("Invalid sort field: " + sortField);
        }

        return PageRequest.of(
                pageNumber - 1,
                pageSize,
                Sort.by(sortDirection, sortField)
        );
    }
}
