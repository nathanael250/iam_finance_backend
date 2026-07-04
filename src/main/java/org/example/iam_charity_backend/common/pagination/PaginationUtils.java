package org.example.iam_charity_backend.common.pagination;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public final class PaginationUtils {

    public static final int MAX_PAGE_SIZE = 10000;

    private PaginationUtils() {
    }

    public static Pageable createPageRequest(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("Page must be greater than or equal to 0");
        }
        if (size < 1) {
            throw new BadRequestException("Size must be greater than or equal to 1");
        }
        if (size > MAX_PAGE_SIZE) {
            throw new BadRequestException("Size must be less than or equal to " + MAX_PAGE_SIZE);
        }
        return PageRequest.of(page, size);
    }
}
