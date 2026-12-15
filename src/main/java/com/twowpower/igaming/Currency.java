package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Currency from API 1.2.0.
 * @param code ISO 4217 currency code.
 * @param symbol Local currency symbol.
 * @param name Currency name.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record Currency(
        @NotNull String code,
        @NotNull String symbol,
        @NotNull String name,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param code ISO 4217 currency code.
     * @param symbol Local currency symbol.
     * @param name Currency name.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public Currency {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(name, "name");
        extensions = Contract.freeze(Currency.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
