package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Publisher from API 1.2.0.
 * @param name Dataset publisher name.
 * @param website Publisher website URL.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record Publisher(
        @NotNull String name,
        @NotNull String website,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param name Dataset publisher name.
     * @param website Publisher website URL.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public Publisher {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(website, "website");
        extensions = Contract.freeze(Publisher.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
