package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Localization from API 1.2.0.
 * @param primary_language Primary language/locale code.
 * @param popular_verticals Popular gambling product categories.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record Localization(
        @NotNull String primary_language,
        @NotNull List<String> popular_verticals,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param primary_language Primary language/locale code.
     * @param popular_verticals Popular gambling product categories.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public Localization {
        Objects.requireNonNull(primary_language, "primary_language");
        popular_verticals = List.copyOf(popular_verticals);
        extensions = Contract.freeze(Localization.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
