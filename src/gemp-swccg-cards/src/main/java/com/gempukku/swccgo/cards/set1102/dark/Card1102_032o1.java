package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;

/**
 * Title: Fear Will Keep Them In Line (V)
 * Text state: o1 (Players Committee Rules Supplement (27 January 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Limit one on each Death Star (the first slip has no limit; the later one allows one on table, even if suspended).
 */
public class Card1102_032o1 extends Card1102_032o {
    public Card1102_032o1() {
        super();
        setGameText("Deploy on Death Star. (Limit one per Death Star) During your control phase, opponent loses 2 Force for each battleground system you control with a Star Destroyer (within 2 parsecs of your Death Star).");
        setTextState(new TextState("1102_32", "PC-E1",
                "Players Committee Rules Supplement (27 January 2003)",
                LocalDate.of(2003, 1, 27), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        Filter virtualFear = Filters.and(Filters.Fear_Will_Keep_Them_In_Line, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().hasVirtualSuffix();
            }
        });
        return Filters.and(super.getGameTextValidDeployTargetFilter(game, self, playCardOptionId, asReact), Filters.not(Filters.hasAttached(virtualFear)));
    }
}
