package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Space Slug
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed "your choice": the owner of Space Slug chooses whether a card it defeats is eaten or relocated to
 * Belly. On the current card (Card4_112) the opponent of the victim chooses, which differs when Space Slug attacks
 * its owner's starfighter.
 */
public class Card4_112o extends Card4_112 {
    public Card4_112o() {
        super();
        setGameText("*Ferocity = two destiny. Habitat: Big One (Asteroid Cave is now Belly). Will attack starfighters (defeated cards are eaten or relocated to Belly, your choice). Once per turn, may open or close mouth.");
        setTextState(new TextState("4_112", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected String getPlayerWhoChooses(SwccgGame game, PhysicalCard self, PhysicalCard victim) {
        return self.getOwner();
    }
}
