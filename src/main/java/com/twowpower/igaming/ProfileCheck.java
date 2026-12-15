package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable ProfileCheck from API 1.2.0.
 * @param http_status HTTP status at collection time; null if unavailable. (nullable)
 * @param final_url Final profile URL after redirects; null if unavailable. (nullable)
 * @param checked_at ISO 8601 timestamp with timezone of the profile check.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record ProfileCheck(
        @Nullable Long http_status,
        @Nullable String final_url,
        @NotNull String checked_at,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param http_status HTTP status at collection time; null if unavailable. (nullable)
     * @param final_url Final profile URL after redirects; null if unavailable. (nullable)
     * @param checked_at ISO 8601 timestamp with timezone of the profile check.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public ProfileCheck {
        Objects.requireNonNull(checked_at, "checked_at");
        extensions = Contract.freeze(ProfileCheck.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
