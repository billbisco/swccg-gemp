package com.gempukku.swccgo.logic.odds;

import com.gempukku.swccgo.logic.asteroid.ShownCard;

/**
 * One thing a player may choose when the game asks them something. The answer is its place in the list.
 *
 * @param kind   where the page shows it: "activate", "card" (on a card in hand), "piece" (on a character on table), "site", "pile", "draw", "end" or "pass"
 * @param action what it does: "activate", "deploy", "insert", "fire", "throw", "drain", "move", "moveAll", "transport", "cancel", "missing", "lose", "loseAll", "pay", "draw", "end" or "pass"
 * @param label  the choice in a few words
 * @param detail what it does, or null
 * @param cost   the Force it uses
 * @param card   the card it is about (in hand, or a character on table), or null
 * @param value  a number that goes with it: how much Force to activate or lose
 * @param site   the site it goes to or happens at (0 to 2), or -1
 * @param target the card id of the character it is done to, or 0
 * @param by     the card id of the player's own character that does it, or 0
 */
public record OddsOption(String kind, String action, String label, String detail, int cost, ShownCard card, int value, int site, int target, int by) {
}
