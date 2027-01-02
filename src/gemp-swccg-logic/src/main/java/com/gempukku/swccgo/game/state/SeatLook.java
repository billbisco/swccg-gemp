package com.gempukku.swccgo.game.state;

/**
 * What a player wears at the table (#2003): looks only, nothing in the game depends on it.
 *
 * @param title the words beside the name, or ""
 * @param back  the id of the card back for the side they play, such as "light-hoth", or "" for the usual one
 * @param mat   the id of the table mat, such as "mat-hoth", or ""
 * @param pod   the id of the paint of their Podracer, such as "pod-red-five", or ""; only a race shows it
 */
public record SeatLook(String title, String back, String mat, String pod) {
    public SeatLook(String title, String back) {
        this(title, back, "", "");
    }
}
