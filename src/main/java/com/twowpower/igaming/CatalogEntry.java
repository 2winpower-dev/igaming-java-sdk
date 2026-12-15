package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable CatalogEntry from API 1.2.0.
 * @param provider_id Stable website provider, brand or software-system identifier.
 * @param name English website label.
 * @param name_ru Russian website label; not a geographic availability flag. (nullable)
 * @param entry_type Provider/brand/software system or a game category.
 * @param website_slug Website profile slug, or null when no profile exists. (nullable)
 * @param source_url Source listing or profile URL.
 * @param profile_url English profile URL, or null. (nullable)
 * @param profile_url_ru Russian profile URL, or null. (nullable)
 * @param logo_url Logo asset URL, or null. (nullable)
 * @param catalog_card_positions_en One-based card positions in the English listing.
 * @param catalog_card_positions_ru One-based card positions in the Russian listing.
 * @param listing_checked_at ISO 8601 timestamp with timezone of listing collection.
 * @param profile_check Profile link check; null for entries without a checked profile. Does not verify licensing. (nullable)
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record CatalogEntry(
        @NotNull String provider_id,
        @NotNull String name,
        @Nullable String name_ru,
        @NotNull EntryType entry_type,
        @Nullable String website_slug,
        @NotNull String source_url,
        @Nullable String profile_url,
        @Nullable String profile_url_ru,
        @Nullable String logo_url,
        @NotNull List<Long> catalog_card_positions_en,
        @NotNull List<Long> catalog_card_positions_ru,
        @NotNull String listing_checked_at,
        @Nullable ProfileCheck profile_check,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param provider_id Stable website provider, brand or software-system identifier.
     * @param name English website label.
     * @param name_ru Russian website label; not a geographic availability flag. (nullable)
     * @param entry_type Provider/brand/software system or a game category.
     * @param website_slug Website profile slug, or null when no profile exists. (nullable)
     * @param source_url Source listing or profile URL.
     * @param profile_url English profile URL, or null. (nullable)
     * @param profile_url_ru Russian profile URL, or null. (nullable)
     * @param logo_url Logo asset URL, or null. (nullable)
     * @param catalog_card_positions_en One-based card positions in the English listing.
     * @param catalog_card_positions_ru One-based card positions in the Russian listing.
     * @param listing_checked_at ISO 8601 timestamp with timezone of listing collection.
     * @param profile_check Profile link check; null for entries without a checked profile. Does not verify licensing. (nullable)
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public CatalogEntry {
        Objects.requireNonNull(provider_id, "provider_id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(entry_type, "entry_type");
        Objects.requireNonNull(source_url, "source_url");
        catalog_card_positions_en = List.copyOf(catalog_card_positions_en);
        catalog_card_positions_ru = List.copyOf(catalog_card_positions_ru);
        Objects.requireNonNull(listing_checked_at, "listing_checked_at");
        extensions = Contract.freeze(CatalogEntry.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
