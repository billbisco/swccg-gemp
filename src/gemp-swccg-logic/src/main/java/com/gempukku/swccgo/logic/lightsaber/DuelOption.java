package com.gempukku.swccgo.logic.lightsaber;

/**
 * One thing a duelist may choose when the match asks them something. The answer is its place in the list.
 *
 * @param kind   where the page shows it: "attack", "card", "combat", "ability", "activate", "stack", "draw", "press", "yield", "pass", "cancel" or "keep"
 * @param action what it does: "strike", "combat", "duel", "throw", "place", "draw", "use", "useBoth", "activate0" to "activate3", "stack", "press", "scheme", "ready", "top", "yield", "pass", "allow",
 *               "again", "redraw", "fetch", "cancel" or the {@link FightCard} played, in lower case
 * @param label  the choice in a few words
 * @param detail what it does, or null
 * @param cost   "Use 2 Force", or null when it is free
 * @param card   the card it is about, or null
 */
public record DuelOption(String kind, String action, String label, String detail, String cost, DuelShownCard card) {
}
