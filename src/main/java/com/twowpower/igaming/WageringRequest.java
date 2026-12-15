package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable WageringRequest from API 1.2.0.
 * @param deposit_amount Deposit in currency units. Use the same currency for deposit and bonus.
 * @param bonus_amount Bonus in the same currency units as the deposit.
 * @param wagering_multiplier Required turnover multiplier; 35 means 35x the wagering base.
 * @param slot_rtp_percent Theoretical RTP in percent, greater than 0 and at most 100; 96.2 means 96.2%.
 * @param wagering_type Select bonus only or deposit plus bonus as the wagering base. (optional)
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record WageringRequest(
        @NotNull Double deposit_amount,
        @NotNull Double bonus_amount,
        @NotNull Double wagering_multiplier,
        @NotNull Double slot_rtp_percent,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL) @Nullable WageringType wagering_type,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param deposit_amount Deposit in currency units. Use the same currency for deposit and bonus.
     * @param bonus_amount Bonus in the same currency units as the deposit.
     * @param wagering_multiplier Required turnover multiplier; 35 means 35x the wagering base.
     * @param slot_rtp_percent Theoretical RTP in percent, greater than 0 and at most 100; 96.2 means 96.2%.
     * @param wagering_type Select bonus only or deposit plus bonus as the wagering base. (optional)
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public WageringRequest {
        Objects.requireNonNull(deposit_amount, "deposit_amount");
        Objects.requireNonNull(bonus_amount, "bonus_amount");
        Objects.requireNonNull(wagering_multiplier, "wagering_multiplier");
        Objects.requireNonNull(slot_rtp_percent, "slot_rtp_percent");
        extensions = Contract.freeze(WageringRequest.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }

    /** Creates a request without extensions.
     * @param deposit deposit
     * @param bonus bonus
     * @param multiplier turnover factor
     * @param rtp theoretical RTP
     * @param type optional calculation mode
     */
    public WageringRequest(@NotNull Double deposit, @NotNull Double bonus, @NotNull Double multiplier,
                           @NotNull Double rtp, @Nullable WageringType type) {
        this(deposit, bonus, multiplier, rtp, type, Map.of());
    }
}
