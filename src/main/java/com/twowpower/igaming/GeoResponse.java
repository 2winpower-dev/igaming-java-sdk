package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable GeoResponse from API 1.2.0.
 * @param country_code ISO 3166-1 alpha-2 country code.
 * @param country_name Country name.
 * @param region Market region.
 * @param tier Market tier label.
 * @param currency Local currency metadata.
 * @param timezones IANA timezone identifiers.
 * @param utc_offset_primary Primary UTC offset recorded in the dataset, in hours; not a live daylight-saving calculation.
 * @param regulation Regulatory profile recorded in the dataset.
 * @param payments Local payment methods and restrictions.
 * @param localization Language and popular product categories.
 * @param marketing_notes Country-specific marketing notes.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record GeoResponse(
        @NotNull String country_code,
        @NotNull String country_name,
        @NotNull String region,
        @NotNull String tier,
        @NotNull Currency currency,
        @NotNull List<String> timezones,
        @NotNull String utc_offset_primary,
        @NotNull Regulation regulation,
        @NotNull Payments payments,
        @NotNull Localization localization,
        @NotNull String marketing_notes,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param country_code ISO 3166-1 alpha-2 country code.
     * @param country_name Country name.
     * @param region Market region.
     * @param tier Market tier label.
     * @param currency Local currency metadata.
     * @param timezones IANA timezone identifiers.
     * @param utc_offset_primary Primary UTC offset recorded in the dataset, in hours; not a live daylight-saving calculation.
     * @param regulation Regulatory profile recorded in the dataset.
     * @param payments Local payment methods and restrictions.
     * @param localization Language and popular product categories.
     * @param marketing_notes Country-specific marketing notes.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public GeoResponse {
        Objects.requireNonNull(country_code, "country_code");
        Objects.requireNonNull(country_name, "country_name");
        Objects.requireNonNull(region, "region");
        Objects.requireNonNull(tier, "tier");
        Objects.requireNonNull(currency, "currency");
        timezones = List.copyOf(timezones);
        Objects.requireNonNull(utc_offset_primary, "utc_offset_primary");
        Objects.requireNonNull(regulation, "regulation");
        Objects.requireNonNull(payments, "payments");
        Objects.requireNonNull(localization, "localization");
        Objects.requireNonNull(marketing_notes, "marketing_notes");
        extensions = Contract.freeze(GeoResponse.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
