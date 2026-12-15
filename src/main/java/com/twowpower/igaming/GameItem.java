package com.twowpower.igaming;

import java.util.*;
import org.jetbrains.annotations.*;

/** Immutable GameItem from API 1.2.0.
 * @param game_id Unique game identifier.
 * @param title Game title.
 * @param slug URL-friendly game title.
 * @param provider Provider associated with this game.
 * @param category Game category.
 * @param mechanics Game mechanics description.
 * @param grid_layout Grid layout as columns x rows, or a game-specific layout label.
 * @param rtp_default_percent Default theoretical return to player, in percent; 96.48 means 96.48%.
 * @param rtp_ranges_available Whether alternative RTP configurations are available.
 * @param volatility Qualitative volatility label.
 * @param max_win_multiplier Maximum win as a multiple of the stake; 21100 means 21100x.
 * @param min_bet_usd Minimum stake in US dollars.
 * @param max_bet_usd Maximum stake in US dollars.
 * @param release_date Release date in YYYY-MM-DD format.
 * @param features Game feature labels.
 * @param themes Game theme labels.
 * @param mobile_optimized Whether the game is optimized for mobile devices.
 * @param extensions additional wire members, with explicit JSON null represented by JsonNull
 */
public record GameItem(
        @NotNull String game_id,
        @NotNull String title,
        @NotNull String slug,
        @NotNull GameProvider provider,
        @NotNull String category,
        @NotNull String mechanics,
        @NotNull String grid_layout,
        @NotNull Double rtp_default_percent,
        @NotNull Boolean rtp_ranges_available,
        @NotNull String volatility,
        @NotNull Long max_win_multiplier,
        @NotNull Double min_bet_usd,
        @NotNull Double max_bet_usd,
        @NotNull String release_date,
        @NotNull List<String> features,
        @NotNull List<String> themes,
        @NotNull Boolean mobile_optimized,
        @NotNull Map<String, JsonValue> extensions) {
    /** Copies collections and checks required references.
     * @param game_id Unique game identifier.
     * @param title Game title.
     * @param slug URL-friendly game title.
     * @param provider Provider associated with this game.
     * @param category Game category.
     * @param mechanics Game mechanics description.
     * @param grid_layout Grid layout as columns x rows, or a game-specific layout label.
     * @param rtp_default_percent Default theoretical return to player, in percent; 96.48 means 96.48%.
     * @param rtp_ranges_available Whether alternative RTP configurations are available.
     * @param volatility Qualitative volatility label.
     * @param max_win_multiplier Maximum win as a multiple of the stake; 21100 means 21100x.
     * @param min_bet_usd Minimum stake in US dollars.
     * @param max_bet_usd Maximum stake in US dollars.
     * @param release_date Release date in YYYY-MM-DD format.
     * @param features Game feature labels.
     * @param themes Game theme labels.
     * @param mobile_optimized Whether the game is optimized for mobile devices.
     * @param extensions additional wire members, with explicit JSON null represented by JsonNull
     */
    public GameItem {
        Objects.requireNonNull(game_id, "game_id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(slug, "slug");
        Objects.requireNonNull(provider, "provider");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(mechanics, "mechanics");
        Objects.requireNonNull(grid_layout, "grid_layout");
        Objects.requireNonNull(rtp_default_percent, "rtp_default_percent");
        Objects.requireNonNull(rtp_ranges_available, "rtp_ranges_available");
        Objects.requireNonNull(volatility, "volatility");
        Objects.requireNonNull(max_win_multiplier, "max_win_multiplier");
        Objects.requireNonNull(min_bet_usd, "min_bet_usd");
        Objects.requireNonNull(max_bet_usd, "max_bet_usd");
        Objects.requireNonNull(release_date, "release_date");
        features = List.copyOf(features);
        themes = List.copyOf(themes);
        Objects.requireNonNull(mobile_optimized, "mobile_optimized");
        extensions = Contract.freeze(GameItem.class, extensions);
    }

    /** @return immutable additional JSON members */
    @com.fasterxml.jackson.annotation.JsonAnyGetter
    public @NotNull Map<String, JsonValue> extensions() { return extensions; }
}
