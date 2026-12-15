package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable Restrictions from API 1.2.0.
 * @param legal_gambling_age legal gambling age
 * @param crypto_allowed crypto allowed
 * @param credit_cards_allowed credit cards allowed
 */
public record Restrictions(
        @NotNull Long legal_gambling_age,
        @NotNull Boolean crypto_allowed,
        @NotNull Boolean credit_cards_allowed) {
    /** Copies collections and checks required references.
     * @param legal_gambling_age legal gambling age
     * @param crypto_allowed crypto allowed
     * @param credit_cards_allowed credit cards allowed
     */
    public Restrictions {
        Objects.requireNonNull(legal_gambling_age, "legal_gambling_age");
        Objects.requireNonNull(crypto_allowed, "crypto_allowed");
        Objects.requireNonNull(credit_cards_allowed, "credit_cards_allowed");
    }
}
