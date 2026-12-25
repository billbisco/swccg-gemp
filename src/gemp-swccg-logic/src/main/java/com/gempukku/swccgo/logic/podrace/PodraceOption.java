package com.gempukku.swccgo.logic.podrace;

/**
 * One thing a racer may choose when the race asks them something. The answer is its place in the list.
 *
 * @param kind   where the page shows it: "draw", "pitstop", "prep", "card", "ability", "done", "keep", "cancel" or "pick"
 * @param action what it does: "draw", "pitstop", "prep", "done", "redraw", "repair", "attempt", "hit", "collision", "peek",
 *               "shoot", "stepBack", "neck", "trade", "bay", "teemto", "ben", "sebulba", "cancel", "allow" or "pick"
 * @param label  the choice in a few words
 * @param detail what it does, or null
 * @param cost   "Use 2 Force", or null when it is free
 * @param card   the card it is about, or null
 */
public record PodraceOption(String kind, String action, String label, String detail, String cost, PodraceShownCard card) {
}
