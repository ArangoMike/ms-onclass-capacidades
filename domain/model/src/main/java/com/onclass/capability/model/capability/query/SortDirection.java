package com.onclass.capability.model.capability.query;

import com.onclass.capability.model.capability.exception.CapabilityQueryError;
import com.onclass.capability.model.capability.exception.InvalidCapabilityQueryException;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@RequiredArgsConstructor
public enum SortDirection {

    ASCENDING("asc"),
    DESCENDING("desc");

    private final String value;

    public static SortDirection from(String value) {
        return Arrays.stream(values())
                .filter(direction -> direction.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new InvalidCapabilityQueryException(
                        CapabilityQueryError.CAPABILITY_SORT_DIRECTION_INVALID));
    }
}
