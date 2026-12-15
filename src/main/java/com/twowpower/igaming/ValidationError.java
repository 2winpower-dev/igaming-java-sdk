package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable ValidationError from API 1.2.0.
 * @param loc loc
 * @param msg msg
 * @param type type
 * @param input input (optional)
 * @param ctx ctx (optional)
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record ValidationError(
        @NotNull List<Location> loc,
        @NotNull String msg,
        @NotNull String type,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL) @Nullable JsonValue input,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL) @Nullable Map<String, JsonValue> ctx,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param loc loc
     * @param msg msg
     * @param type type
     * @param input input (optional)
     * @param ctx ctx (optional)
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public ValidationError {
        loc = List.copyOf(loc);
        Objects.requireNonNull(msg, "msg");
        Objects.requireNonNull(type, "type");
        if (ctx != null) ctx = Map.copyOf(ctx);
        extensions = Contract.freeze(ValidationError.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
