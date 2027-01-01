package com.gempukku.swccgo.logic.senatebattle;

/**
 * One thing a side may choose when it is asked something. The answer is its place in the list.
 *
 * <p>A card that needs a target has one option for each target, and a card that can do two things has options with
 * different actions; the page puts those with the same card together.</p>
 *
 * @param kind   "position", "deploy", "card", "text" (a game text), "whip", "lobby", "draw", "pick", "forfeit", "take", "pass" or "end"
 * @param action what it does exactly: the kind again, or a {@link Tactic} in lower case, with "_retrieve", "_fetch", "_activate", "_send" or
 *               "_destiny" for one of two uses, "_use" for a Political Effect on the table, or a {@link Politician} in lower case for a game text
 * @param label  the choice in a few words
 * @param detail what it does, or null
 * @param cost   "Use 2 Force", or null when it is free
 * @param card   the card it is about, or null
 * @param actor  the card id of the own politician who does it, or 0; for a Political Effect, the one in hand who is placed there
 * @param target the card id of the politician or Effect it is about, or 0
 * @param value  a number that goes with it, or null
 */
public record SenateBattleOption(String kind, String action, String label, String detail, String cost, ShownCard card, int actor, int target, Integer value) {
    public static SenateBattleOption of(String kind, String action, String label, String detail) {
        return new SenateBattleOption(kind, action, label, detail, null, null, 0, 0, null);
    }
}
