package com.example.policydq.core;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * An ordered, immutable collection of {@link DataRecord}s produced by a parser.
 */
public record Dataset(List<DataRecord> records) {

    public Dataset {
        Objects.requireNonNull(records, "records must not be null");
        records = Collections.unmodifiableList(records);
    }

    public int size() {
        return records.size();
    }
}
