package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Jurisdiction from API 1.2.0.
 * @param country_code country code
 * @param country_name country name
 * @param region region
 */
public record Jurisdiction(
        @NotNull String country_code,
        @NotNull String country_name,
        @NotNull String region) {
    /** Copies collections and checks required references.
     * @param country_code country code
     * @param country_name country name
     * @param region region
     */
    public Jurisdiction {
        Objects.requireNonNull(country_code, "country_code");
        Objects.requireNonNull(country_name, "country_name");
        Objects.requireNonNull(region, "region");
    }
}
