package com.gempukku.swccgo.logic.asteroid;

/**
 * One thing a player may choose when the dogfight asks them something. The answer is its place in the list.
 *
 * @param kind   where the page shows it: "activate", "card" (on a card in hand), "fire", "ability", "draw", "end" or "pass"
 * @param action what it does: "activate", "return", "deploy", "play", "playLost" (as a Lost Interrupt), "self", "other", "fire", "swap", "concentrate", "slug" (the own Space Slug attacks), "attackSlug", "destiny", "redraw", "draw", "end" or "pass"
 * @param label  the choice in a few words
 * @param detail what it does, or null
 * @param cost   the Force it uses
 * @param card   the card it is about, or null
 * @param value  a number that goes with it: how much Force to activate, or to fire with
 */
public record AsteroidOption(String kind, String action, String label, String detail, int cost, ShownCard card, int value) {
}
