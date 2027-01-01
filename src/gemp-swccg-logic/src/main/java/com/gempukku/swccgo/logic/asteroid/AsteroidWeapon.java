package com.gempukku.swccgo.logic.asteroid;

/**
 * A starship weapon as printed.
 *
 * @param blueprintId the card
 * @param force       the Force it takes to fire, unless {@code x}
 * @param bonus       what is added to its destiny against a starfighter
 * @param x           whether 0 to 3 Force may be used to add as much to its destiny
 */
public record AsteroidWeapon(String blueprintId, int force, int bonus, boolean x) {
    public static final int MOST_X = 3;
}
