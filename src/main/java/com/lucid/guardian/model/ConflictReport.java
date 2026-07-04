package com.lucid.guardian.model;

import java.util.List;

public record ConflictReport(
        boolean hasConflicts,
        List<FieldConflict> conflicts,
        String severity  // LOW, MEDIUM, HIGH, CRITICAL
) {
    public record FieldConflict(
            String fieldName,
            String currentValue,
            String incomingValue,
            String conflictType  // VALUE_MISMATCH, STALE_UPDATE, DUPLICATE, BUSINESS_RULE
    ) {}

    public static ConflictReport none() {
        return new ConflictReport(false, List.of(), "NONE");
    }
}
