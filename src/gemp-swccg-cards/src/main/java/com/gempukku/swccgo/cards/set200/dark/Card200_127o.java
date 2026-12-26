package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 0
 * Type: Starship
 * Title: Black 2 (V)
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * All Wings Report In and Organized Attack are canceled at any time and anywhere, not only while Black 2 is in battle.
 */
public class Card200_127o extends Card200_127 {
    public Card200_127o() {
        super();
        setGameText("May add 1 pilot. During your deploy phase, may [upload] one Pride Of The Empire. All Wings Report In and Organized Attack are canceled. While DS-61-2 piloting, immune to attrition < 5.");
        setTextState(new TextState("200_127", "Printed",
                "Players Committee release sheet Set-0.pdf, Internet Archive capture of 6 August 2016, p. 7",
                LocalDate.of(2016, 8, 6), LocalDate.of(2017, 7, 4)));
    }

    @Override
    protected boolean cancelsInterrupts(SwccgGame game, PhysicalCard self) {
        return true;
    }
}
