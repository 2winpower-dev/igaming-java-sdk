package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable HTTPValidationError from API 1.2.0.
 * @param detail detail (optional)
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record HTTPValidationError(
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL) @Nullable List<ValidationError> detail,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param detail detail (optional)
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public HTTPValidationError {
        if (detail != null) detail = List.copyOf(detail);
        extensions = Contract.freeze(HTTPValidationError.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
