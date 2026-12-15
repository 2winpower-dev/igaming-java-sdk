package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable RegulatorySource from API 1.2.0.
 * @param title title
 * @param url url
 */
public record RegulatorySource(
        @NotNull String title,
        @NotNull String url) {
    /** Copies collections and checks required references.
     * @param title title
     * @param url url
     */
    public RegulatorySource {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(url, "url");
    }
}
