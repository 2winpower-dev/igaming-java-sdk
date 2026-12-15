package com.twowpower.igaming;

import java.math.BigDecimal;
import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable JSON values. Decimal values preserve magnitude, not lexical spelling. */
public sealed interface JsonValue {
    /** @return the scalar or immutable container, or null for JSON null */
    @com.fasterxml.jackson.annotation.JsonValue
    @Nullable Object value();

    /** Explicit JSON null. */
    enum JsonNull implements JsonValue {
        /** Singleton. */
        INSTANCE;
        public Object value() { return null; }
    }

    /** @param value JSON text */
    record JsonString(@NotNull String value) implements JsonValue {
        /** Checks the value.
         * @param value immutable component or source for a defensive copy
         */
        public JsonString { Objects.requireNonNull(value); }
    }
    /** @param value JSON boolean */
    record JsonBoolean(@NotNull Boolean value) implements JsonValue {
        /** Checks the value.
         * @param value immutable component or source for a defensive copy
         */
        public JsonBoolean { Objects.requireNonNull(value); }
    }
    /**
     * Exact decimal with at most 1000 significant digits. The absolute scale and
     * adjusted exponent must each be at most 2000. On the wire, the explicit
     * exponent has the same bound and the complete token is at most 1000 characters.
     * @param value exact decimal
     */
    record JsonNumber(@NotNull BigDecimal value) implements JsonValue {
        /** Normalizes insignificant zeros.
         * @param value immutable component or source for a defensive copy
         */
        public JsonNumber {
            validate(value);
            value = value.stripTrailingZeros();
            spelling(value);
        }

        // Normalizing a long integer with trailing zeros can lengthen its scientific form.
        static String spelling(BigDecimal normalized) {
            String text = normalized.toString();
            if (text.length() <= 1000) return text;
            String coefficient = normalized.unscaledValue().toString();
            int shift = -normalized.scale();
            if (shift >= 0 && coefficient.length() + shift <= 1000)
                return coefficient + "0".repeat(shift);
            String compact = coefficient + "e" + shift;
            if (compact.length() > 1000) throw new IllegalArgumentException("Decimal token limit");
            return compact;
        }

        static void validate(BigDecimal number) {
            // Bound the coefficient before computing precision or stripping zeros.
            if (number.unscaledValue().bitLength() > 3322 || number.precision() > 1000)
                throw new IllegalArgumentException("Decimal precision limit");
            if (Math.abs((long) number.scale()) > 2000)
                throw new IllegalArgumentException("Decimal scale limit");
            if (number.precision() - 1 - number.scale() > 2000)
                throw new IllegalArgumentException("Decimal exponent limit");
        }
    }
    /** @param value array members including explicit JsonNull */
    record JsonArray(@NotNull List<JsonValue> value) implements JsonValue {
        /** Takes a snapshot.
         * @param value immutable component or source for a defensive copy
         */
        public JsonArray { value = List.copyOf(value); }
    }
    /** @param value object members */
    record JsonObject(@NotNull Map<String, JsonValue> value) implements JsonValue {
        /** Takes a snapshot.
         * @param value immutable component or source for a defensive copy
         */
        public JsonObject { value = Map.copyOf(value); }
    }
}
