package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Regulators from API 1.2.0.
 * @param recorded_name recorded name
 */
public record Regulators(
        @NotNull String recorded_name) {
    /** Copies collections and checks required references.
     * @param recorded_name recorded name
     */
    public Regulators {
        Objects.requireNonNull(recorded_name, "recorded_name");
    }
}
