package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Title: Theron Nett (V)
 * Text state: o (Virtual Set 4 release slip (Players Committee, 4 May 2016); docs/legacy-versions.md "Text states")
 * <p>
 * Costs 1 Force aboard Red 10 too.
 */
public class Card204_012o extends Card204_012 {
    public Card204_012o() {
        super();
        setGameText("[Pilot] 2. While at a battleground system, opponent's starships may not 'cloak.' May lose 1 Force to cancel a just-drawn weapon destiny targeting a starship he is piloting.");
        setTextState(new TextState("204_12", "Printed",
                "Virtual Set 4 release slip (Players Committee, 4 May 2016)",
                LocalDate.of(2016, 5, 4), LocalDate.of(2016, 6, 29)));
    }

    @Override
    protected boolean mustLoseForce(SwccgGame game, PhysicalCard self) {
        return true;
    }
}
