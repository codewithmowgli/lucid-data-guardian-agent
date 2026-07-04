package com.lucid.guardian.model;

import java.util.List;

public record ValidationResult(
        boolean valid,
        List<String> errors,
        List<String> warnings
) {
    public static ValidationResult pass() {
        return new ValidationResult(true, List.of(), List.of());
    }

    public static ValidationResult fail(List<String> errors) {
        return new ValidationResult(false, errors, List.of());
    }
}
