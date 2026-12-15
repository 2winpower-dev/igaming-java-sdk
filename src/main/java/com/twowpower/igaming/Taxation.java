package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Taxation from API 1.2.0.
 * @param reported_tax_ggr_percent Value recorded in GEO, where 13 means 13%. Its rate and basis are unverified. (nullable)
 * @param basis basis (nullable)
 */
public record Taxation(
        @Nullable Double reported_tax_ggr_percent,
        @Nullable String basis) {
    /** Copies collections and checks required references.
     * @param reported_tax_ggr_percent Value recorded in GEO, where 13 means 13%. Its rate and basis are unverified. (nullable)
     * @param basis basis (nullable)
     */
    public Taxation {
        
    }
}
