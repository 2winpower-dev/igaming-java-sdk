package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable ComplianceReport from API 1.2.0.
 * @param schema_version schema version
 * @param jurisdiction jurisdiction
 * @param regulators regulators
 * @param licensing licensing
 * @param taxation taxation
 * @param restrictions restrictions
 * @param provenance provenance
 * @param sources sources
 * @param notice notice
 */
public record ComplianceReport(
        @NotNull String schema_version,
        @NotNull Jurisdiction jurisdiction,
        @NotNull Regulators regulators,
        @NotNull Licensing licensing,
        @NotNull Taxation taxation,
        @NotNull Restrictions restrictions,
        @NotNull ReportProvenance provenance,
        @NotNull List<RegulatorySource> sources,
        @NotNull String notice) {
    /** Copies collections and checks required references.
     * @param schema_version schema version
     * @param jurisdiction jurisdiction
     * @param regulators regulators
     * @param licensing licensing
     * @param taxation taxation
     * @param restrictions restrictions
     * @param provenance provenance
     * @param sources sources
     * @param notice notice
     */
    public ComplianceReport {
        Objects.requireNonNull(schema_version, "schema_version");
        Objects.requireNonNull(jurisdiction, "jurisdiction");
        Objects.requireNonNull(regulators, "regulators");
        Objects.requireNonNull(licensing, "licensing");
        Objects.requireNonNull(taxation, "taxation");
        Objects.requireNonNull(restrictions, "restrictions");
        Objects.requireNonNull(provenance, "provenance");
        sources = List.copyOf(sources);
        Objects.requireNonNull(notice, "notice");
    }
}
