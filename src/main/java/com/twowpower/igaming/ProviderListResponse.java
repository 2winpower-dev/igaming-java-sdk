package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable ProviderListResponse from API 1.2.0.
 * @param total_providers Number of returned provider, brand or software-system records (not distinct licensed legal entities).
 * @param providers Records from the new website export only.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record ProviderListResponse(
        @NotNull Long total_providers,
        @NotNull List<ProviderItem> providers,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param total_providers Number of returned provider, brand or software-system records (not distinct licensed legal entities).
     * @param providers Records from the new website export only.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public ProviderListResponse {
        Objects.requireNonNull(total_providers, "total_providers");
        providers = List.copyOf(providers);
        extensions = Contract.freeze(ProviderListResponse.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
