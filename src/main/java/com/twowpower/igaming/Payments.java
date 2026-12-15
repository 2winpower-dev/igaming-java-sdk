package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Payments from API 1.2.0.
 * @param top_methods Common local payment method names.
 * @param crypto_allowed Whether cryptocurrency payments are marked as allowed.
 * @param credit_cards_allowed Whether credit card payments are marked as allowed.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record Payments(
        @NotNull List<String> top_methods,
        @NotNull Boolean crypto_allowed,
        @NotNull Boolean credit_cards_allowed,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param top_methods Common local payment method names.
     * @param crypto_allowed Whether cryptocurrency payments are marked as allowed.
     * @param credit_cards_allowed Whether credit card payments are marked as allowed.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public Payments {
        top_methods = List.copyOf(top_methods);
        Objects.requireNonNull(crypto_allowed, "crypto_allowed");
        Objects.requireNonNull(credit_cards_allowed, "credit_cards_allowed");
        extensions = Contract.freeze(Payments.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
