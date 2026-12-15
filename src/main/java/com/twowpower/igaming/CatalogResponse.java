package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable CatalogResponse from API 1.2.0.
 * @param schema_version Export schema version, independent of the API version.
 * @param generated_at ISO 8601 export generation timestamp with timezone.
 * @param publisher Website export publisher.
 * @param source_catalogs English and Russian source listing URLs.
 * @param source_sitemap Source sitemap URL.
 * @param scope Scope of collection.
 * @param coverage Collection counts and coverage checks; not a count of licensed legal entities.
 * @param data_policy Collection policy, missing values and interpretation limits.
 * @param total_entries Number of entries in the complete export.
 * @param entries Provider records and separate game categories.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record CatalogResponse(
        @NotNull String schema_version,
        @NotNull String generated_at,
        @NotNull Publisher publisher,
        @NotNull List<String> source_catalogs,
        @NotNull String source_sitemap,
        @NotNull String scope,
        @NotNull Map<String, JsonValue> coverage,
        @NotNull Map<String, String> data_policy,
        @NotNull Long total_entries,
        @NotNull List<CatalogEntry> entries,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param schema_version Export schema version, independent of the API version.
     * @param generated_at ISO 8601 export generation timestamp with timezone.
     * @param publisher Website export publisher.
     * @param source_catalogs English and Russian source listing URLs.
     * @param source_sitemap Source sitemap URL.
     * @param scope Scope of collection.
     * @param coverage Collection counts and coverage checks; not a count of licensed legal entities.
     * @param data_policy Collection policy, missing values and interpretation limits.
     * @param total_entries Number of entries in the complete export.
     * @param entries Provider records and separate game categories.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public CatalogResponse {
        Objects.requireNonNull(schema_version, "schema_version");
        Objects.requireNonNull(generated_at, "generated_at");
        Objects.requireNonNull(publisher, "publisher");
        source_catalogs = List.copyOf(source_catalogs);
        Objects.requireNonNull(source_sitemap, "source_sitemap");
        Objects.requireNonNull(scope, "scope");
        coverage = Map.copyOf(coverage);
        data_policy = Map.copyOf(data_policy);
        Objects.requireNonNull(total_entries, "total_entries");
        entries = List.copyOf(entries);
        extensions = Contract.freeze(CatalogResponse.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
