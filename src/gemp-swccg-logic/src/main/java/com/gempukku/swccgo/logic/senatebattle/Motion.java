package com.gempukku.swccgo.logic.senatebattle;

/**
 * A motion before the Senate: what a battle is fought about, and what is joked about. It changes no number.
 *
 * @param id          "RANCOR_FREEDOM"
 * @param blueprintId the card shown
 * @param title       the title of that card
 * @param issue       what it is about; two motions in a row are about different things
 * @param resolution  the motion in a sentence
 */
public record Motion(String id, String blueprintId, String title, Issue issue, String resolution) {
    @Override
    public String toString() {
        return id;
    }
}
