package com.onclass.capability.model.capability.query;

import com.onclass.capability.model.capability.exception.CapabilityQueryError;
import com.onclass.capability.model.capability.exception.InvalidCapabilityQueryException;

public record CapabilityQuery(int page, int size, CapabilitySort sort, SortDirection direction) {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 10;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 20;

    public static CapabilityQuery create(Integer page, Integer size, String sortBy, String direction) {
        return new CapabilityQuery(
                page == null ? DEFAULT_PAGE : validatePage(page),
                size == null ? DEFAULT_SIZE : validateSize(size),
                sortBy == null ? CapabilitySort.NAME : CapabilitySort.from(sortBy),
                direction == null ? SortDirection.ASCENDING : SortDirection.from(direction));
    }

    public long offset() {
        return (long) page * size;
    }

    private static int validatePage(int page) {
        if (page < 0) {
            throw new InvalidCapabilityQueryException(CapabilityQueryError.CAPABILITY_PAGE_NEGATIVE);
        }
        return page;
    }

    private static int validateSize(int size) {
        if (size < MIN_SIZE || size > MAX_SIZE) {
            throw new InvalidCapabilityQueryException(CapabilityQueryError.CAPABILITY_PAGE_SIZE_OUT_OF_RANGE);
        }
        return size;
    }
}
