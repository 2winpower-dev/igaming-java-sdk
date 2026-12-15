package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable WageringCalculationResponse from API 1.2.0.
 * @param wagering_type Whether turnover is based on bonus only or deposit plus bonus.
 * @param total_turnover_required Required betting turnover in the same currency units as deposit_amount and bonus_amount, rounded to 2 decimal places.
 * @param house_edge_percent 100 minus slot RTP, in percentage points; 3.8 means 3.8%.
 * @param expected_theoretical_ggr Turnover multiplied by house edge / 100, in input currency units, rounded to 2 decimal places. Theoretical gross gaming revenue before bonus cost.
 * @param player_expected_value_ev Wagering base minus theoretical GGR, in input currency units, rounded to 2 decimal places. Base is bonus for bonus_only and deposit plus bonus otherwise; this is not net profit after subtracting the deposit.
 * @param is_profitable_for_operator True when unrounded theoretical GGR exceeds the bonus amount; ignores other operator costs.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record WageringCalculationResponse(
        @NotNull WageringType wagering_type,
        @NotNull Double total_turnover_required,
        @NotNull Double house_edge_percent,
        @NotNull Double expected_theoretical_ggr,
        @NotNull Double player_expected_value_ev,
        @NotNull Boolean is_profitable_for_operator,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param wagering_type Whether turnover is based on bonus only or deposit plus bonus.
     * @param total_turnover_required Required betting turnover in the same currency units as deposit_amount and bonus_amount, rounded to 2 decimal places.
     * @param house_edge_percent 100 minus slot RTP, in percentage points; 3.8 means 3.8%.
     * @param expected_theoretical_ggr Turnover multiplied by house edge / 100, in input currency units, rounded to 2 decimal places. Theoretical gross gaming revenue before bonus cost.
     * @param player_expected_value_ev Wagering base minus theoretical GGR, in input currency units, rounded to 2 decimal places. Base is bonus for bonus_only and deposit plus bonus otherwise; this is not net profit after subtracting the deposit.
     * @param is_profitable_for_operator True when unrounded theoretical GGR exceeds the bonus amount; ignores other operator costs.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public WageringCalculationResponse {
        Objects.requireNonNull(wagering_type, "wagering_type");
        Objects.requireNonNull(total_turnover_required, "total_turnover_required");
        Objects.requireNonNull(house_edge_percent, "house_edge_percent");
        Objects.requireNonNull(expected_theoretical_ggr, "expected_theoretical_ggr");
        Objects.requireNonNull(player_expected_value_ev, "player_expected_value_ev");
        Objects.requireNonNull(is_profitable_for_operator, "is_profitable_for_operator");
        extensions = Contract.freeze(WageringCalculationResponse.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
