package com.example.policydq.core;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;

/**
 * One row of a dataset. {@code index} is 1-based for human-readable messages.
 * Field values may be {@code null} if the field was absent in the source.
 */
public record DataRecord(int index, Map<String, String> fields) {

    public DataRecord {
        Objects.requireNonNull(fields, "fields must not be null");
        fields = Collections.unmodifiableMap(fields);
    }

    /**
     * Returns the value for {@code fieldName}, or {@code null} if absent.
     */
    public @Nullable String field(String fieldName) {
        return fields.get(fieldName);
    }
}
