package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Title: Fear Will Keep Them In Line (V)
 * Text state: o (Original Virtual Set 2 slip (by 27 January 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Any number of copies may be on table; the rules supplement of 27 January 2003 limited it to one per Death Star.
 */
public class Card1102_032o extends Card1102_032 {
    public Card1102_032o() {
        super();
        setGameText("Deploy on Death Star. During your control phase, opponent loses 2 Force for each battleground system within 2 parsecs of your Death Star that you control with a Star Destroyer.");
        setTextState(new TextState("1102_32", "Printed",
                "Original Virtual Set 2 slip (by 27 January 2003)",
                LocalDate.of(2003, 1, 27), LocalDate.of(2003, 1, 27)));
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return true;
    }
}
