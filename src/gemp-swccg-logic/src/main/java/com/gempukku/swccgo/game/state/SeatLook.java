package com.gempukku.swccgo.game.state;

/**
 * What a player wears at the table (#2003): looks only, nothing in the game depends on it.
 *
 * @param title the words beside the name, or ""
 * @param back  the id of the card back for the side they play, such as "light-hoth", or "" for the usual one
 * @param mat   the id of the table mat, such as "mat-hoth", or ""
 * @param pod   the id of the paint of their Podracer, such as "pod-red-five", or ""; only a race shows it
 * @param shelf the id of the keepsake at their edge of the 3D table, such as "shelf-dice", or "" (#2016)
 * @param scene the id of what everybody sees when they win, such as "scene-star-jump", or "" (#2018)
 */
public record SeatLook(String title, String back, String mat, String pod, String shelf, String scene) {
    public SeatLook(String title, String back, String mat, String pod) {
        this(title, back, mat, pod, "", "");
    }

    public SeatLook(String title, String back) {
        this(title, back, "", "");
    }
}
