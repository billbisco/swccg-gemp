package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Special Modifications as printed (Premiere): deploys on any starship, the opponent's too.
 */
public class Card1_065o extends Card1_065 {
    public Card1_065o() {
        super();
        setGameText("Use 1 Force to deploy on any starship to add 2 to its armor or maneuver. If on Millenium Falcon with Han, Lando or Chewie piloting, also adds 2 to power and forfeit.");
        setTextState(new TextState("1_65", "Printed",
                "Premiere printing (Decipher, December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2017, 5, 31)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.starship;
    }
}
