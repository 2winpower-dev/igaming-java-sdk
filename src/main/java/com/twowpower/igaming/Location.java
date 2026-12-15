package com.twowpower.igaming;

import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/** A validation path component. */
public sealed interface Location {
    /** @return field name or integer index */
    @com.fasterxml.jackson.annotation.JsonValue
    @NotNull Object value();

    /** @param value field name */
    record Field(@NotNull String value) implements Location {
        /** Checks the name.
         * @param value immutable component or source for a defensive copy
         */
        public Field { Objects.requireNonNull(value); }
    }
    /** @param value exact signed integer */
    record Index(@NotNull Long value) implements Location {
        /** Checks the index.
         * @param value immutable component or source for a defensive copy
         */
        public Index { Objects.requireNonNull(value); }
    }
}
