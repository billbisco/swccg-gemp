package com.gempukku.swccgo.logic.senate;

/**
 * One thing a delegation may choose when the debate asks it something. The answer is its place in the list.
 *
 * @param kind   where the page shows it: "speech", "join", "card", "ability", "motion", "comeback", "pick", "yield", "pass" or "cancel"
 * @param action what it does: "case", "thunder", "accuse", "join", "draw", "yield", "pass", "motion", "comeback", "pick", "keep", "sense",
 *               a {@link Tactic} in lower case or the name of an ability
 * @param label  the choice in a few words
 * @param detail what it does, or null
 * @param cost   "Use 2 Force", or null when it is free
 * @param card   the card it is about, or null
 * @param actor  the card id of the delegate who does it, or 0
 * @param target the card id of the delegate it is about, or 0
 * @param value  the votes it is worth before a destiny, or null
 */
public record SenateOption(String kind, String action, String label, String detail, String cost, ShownCard card, int actor, int target, Integer value) {
    public static SenateOption of(String kind, String action, String label, String detail) {
        return new SenateOption(kind, action, label, detail, null, null, 0, 0, null);
    }
}
