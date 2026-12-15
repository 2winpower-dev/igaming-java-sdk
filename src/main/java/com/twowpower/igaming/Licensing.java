package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Licensing from API 1.2.0.
 * @param recorded_status Classification recorded in GEO.
 * @param local_license_available local license available
 */
public record Licensing(
        @NotNull String recorded_status,
        @NotNull Boolean local_license_available) {
    /** Copies collections and checks required references.
     * @param recorded_status Classification recorded in GEO.
     * @param local_license_available local license available
     */
    public Licensing {
        Objects.requireNonNull(recorded_status, "recorded_status");
        Objects.requireNonNull(local_license_available, "local_license_available");
    }
}
