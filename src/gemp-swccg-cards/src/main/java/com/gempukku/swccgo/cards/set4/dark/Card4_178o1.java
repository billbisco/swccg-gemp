package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Title: IG-88's Pulse Cannon
 * Text state: o1 (Revised Dagobah, white border (Decipher, December 1999); docs/legacy-versions.md "Text states")
 * <p>
 * May not target creatures. Uses defense value, unlike the April 1997 card.
 */
public class Card4_178o1 extends Card4_178 {
    public Card4_178o1() {
        super();
        setGameText("Use 1 Force to deploy on IG-88, 4 on your other warrior. Adds 2 to power. May target X non-droid characters using X Force. Draw destiny for each. If destiny = 0, character is power -1 and forfeit -1 until end of turn. If destiny -1 > defense value, target hit.");
        setTextState(new TextState("4_178", "D-E1",
                "Revised Dagobah, white border (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2018, 7, 8)));
    }

    @Override
    protected boolean mayTargetCreatures() {
        return false;
    }
}
