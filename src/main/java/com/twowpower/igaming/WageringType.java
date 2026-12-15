package com.twowpower.igaming;

/** Allowed wagering_type values. */
public enum WageringType {
    /** Wire value bonus_only. */
    @com.fasterxml.jackson.annotation.JsonProperty("bonus_only") BONUS_ONLY,
    /** Wire value deposit_plus_bonus. */
    @com.fasterxml.jackson.annotation.JsonProperty("deposit_plus_bonus") DEPOSIT_PLUS_BONUS
}
