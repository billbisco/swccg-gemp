package com.gempukku.swccgo.hall;

/**
 * Who may join a table and who may watch its game, as the player who opens it asks for it. Names are those that were
 * typed, separated by commas; {@link HallServer} checks them. Both are open to everybody unless chosen otherwise.
 *
 * @param inviteOnly only the players in {@code invited} may join
 * @param watch      who may watch; those who play always see their game, and an administrator may watch every game
 * @param watchers   the players who may watch with {@link Watch#NAMED}
 */
public record TableAccess(boolean inviteOnly, String invited, Watch watch, String watchers) {
    public enum Watch {ANYONE, NAMED, NOBODY}

    public static final TableAccess OPEN = new TableAccess(false, null, Watch.ANYONE, null);

    /** The older two choices: one list to join by, and a private game that nobody may watch. */
    public static TableAccess of(boolean inviteOnly, String invited, boolean isPrivate) {
        return new TableAccess(inviteOnly, invited, isPrivate ? Watch.NOBODY : Watch.ANYONE, null);
    }

    /** "anyone", "named" or "nobody"; what is not known is nobody, so that a game is never more open than its host meant. */
    public static Watch watchOf(String value) {
        if (value == null || value.isEmpty() || value.equalsIgnoreCase("anyone"))
            return Watch.ANYONE;
        return value.equalsIgnoreCase("named") ? Watch.NAMED : Watch.NOBODY;
    }

    boolean isRestricted() {
        return inviteOnly || watch != Watch.ANYONE;
    }
}
