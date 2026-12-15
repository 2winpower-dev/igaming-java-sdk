package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable GameSearchResponse from API 1.2.0.
 * @param query Original query, before trimming and case normalization.
 * @param total_results Number of matching games returned in items.
 * @param items Matching games; an empty query returns all games.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record GameSearchResponse(
        @NotNull String query,
        @NotNull Long total_results,
        @NotNull List<GameItem> items,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param query Original query, before trimming and case normalization.
     * @param total_results Number of matching games returned in items.
     * @param items Matching games; an empty query returns all games.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public GameSearchResponse {
        Objects.requireNonNull(query, "query");
        Objects.requireNonNull(total_results, "total_results");
        items = List.copyOf(items);
        extensions = Contract.freeze(GameSearchResponse.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
