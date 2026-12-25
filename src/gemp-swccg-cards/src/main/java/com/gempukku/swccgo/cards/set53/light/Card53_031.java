package com.gempukku.swccgo.cards.set53.light;

import com.gempukku.swccgo.cards.set3.light.Card3_031;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Revised Hoth
 * Title: R2 Sensor Array
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * Deploys only on your own R-unit droid; the black-border card (Card3_031) also deploys on opponent's.
 */
public class Card53_031 extends Card3_031 {
    public Card53_031() {
        super();
        setGameText("Deploy on your R-unit droid. Your characters present may move as a 'react' from a creature attack. Also, adds 3 to search party destiny draws at same and adjacent sites.");
        setTextState(new TextState("3_31", "Revised",
                "Revised Hoth reprint (Decipher, October 1998)",
                LocalDate.of(1998, 10, 1), null));
    }

    @Override
    public boolean canBeDeployedOnOpponentsCharacter() {
        return false;
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), Filters.R_unit);
    }
}
