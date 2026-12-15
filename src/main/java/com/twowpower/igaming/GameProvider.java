package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable GameProvider from API 1.2.0.
 * @param id Provider identifier in the game dataset.
 * @param name Provider display name.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record GameProvider(
        @NotNull String id,
        @NotNull String name,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param id Provider identifier in the game dataset.
     * @param name Provider display name.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public GameProvider {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        extensions = Contract.freeze(GameProvider.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
