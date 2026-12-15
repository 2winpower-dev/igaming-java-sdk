package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable ReportProvenance from API 1.2.0.
 * @param kind kind
 * @param profile_url profile url
 * @param data_as_of data as of (nullable)
 */
public record ReportProvenance(
        @NotNull String kind,
        @NotNull String profile_url,
        @Nullable String data_as_of) {
    /** Copies collections and checks required references.
     * @param kind kind
     * @param profile_url profile url
     * @param data_as_of data as of (nullable)
     */
    public ReportProvenance {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(profile_url, "profile_url");
    }
}
