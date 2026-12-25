package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Title: Space Slug
 * Text state: o (Dagobah printing (Decipher, April 1997); same words on Revised Dagobah; docs/legacy-versions.md "Text states")
 * <p>
 * The owner of the Space Slug always chooses between eaten and relocated, even when the victim is their own starfighter.
 */
public class Card4_112o extends Card4_112 {
    public Card4_112o() {
        super();
        setGameText("* Ferocity = two destiny. Habitat: Big One (Asteroid Cave is now Belly). Will attack starfighters (defeated cards are eaten or relocated to Belly, your choice). Once per turn, may open or close mouth.");
        setTextState(new TextState("4_112", "Printed",
                "Dagobah printing (Decipher, April 1997); same words on Revised Dagobah",
                LocalDate.of(1997, 4, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected String getPlayerToChoose(SwccgGame game, PhysicalCard self, PhysicalCard victim) {
        return self.getOwner();
    }
}
