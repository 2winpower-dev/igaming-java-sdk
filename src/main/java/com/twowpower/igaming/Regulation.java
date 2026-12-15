package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Regulation from API 1.2.0.
 * @param status Regulatory classification in the country dataset.
 * @param local_license_available Whether a local gambling license is available.
 * @param regulator_name Regulator name recorded in the dataset.
 * @param legal_gambling_age Minimum gambling age, in years.
 * @param tax_ggr_percent Tax on gross gaming revenue, in percent; 13 means 13%, not 0.13.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record Regulation(
        @NotNull String status,
        @NotNull Boolean local_license_available,
        @NotNull String regulator_name,
        @NotNull Long legal_gambling_age,
        @NotNull Double tax_ggr_percent,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param status Regulatory classification in the country dataset.
     * @param local_license_available Whether a local gambling license is available.
     * @param regulator_name Regulator name recorded in the dataset.
     * @param legal_gambling_age Minimum gambling age, in years.
     * @param tax_ggr_percent Tax on gross gaming revenue, in percent; 13 means 13%, not 0.13.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public Regulation {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(local_license_available, "local_license_available");
        Objects.requireNonNull(regulator_name, "regulator_name");
        Objects.requireNonNull(legal_gambling_age, "legal_gambling_age");
        Objects.requireNonNull(tax_ggr_percent, "tax_ggr_percent");
        extensions = Contract.freeze(Regulation.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
