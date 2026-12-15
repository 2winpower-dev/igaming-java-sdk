package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable ErrorResponse from API 1.2.0.
 * @param detail Human-readable error explanation.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record ErrorResponse(
        @NotNull String detail,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param detail Human-readable error explanation.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public ErrorResponse {
        Objects.requireNonNull(detail, "detail");
        extensions = Contract.freeze(ErrorResponse.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
