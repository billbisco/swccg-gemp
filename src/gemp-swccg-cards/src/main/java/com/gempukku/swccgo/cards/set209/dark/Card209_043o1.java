package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 9
 * Type: Effect
 * Title: Shadows Of The Empire
 * Text state: o1 (PC-E1, 1 November 2018; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E1: Imperial Square only, for 2 Force (the current card: 1 Force); opponent loses Force only during your
 * turn. "May use" has no per-turn limit, as on the current card.
 */
public class Card209_043o1 extends Card209_043o {
    public Card209_043o1() {
        super();
        setGameText("If Agents Of Black Sun on table, deploy on table. May use 2 Force to [download] Imperial Square. Once per turn, if Emperor on Coruscant, may draw top card of Force Pile (if during your turn and you occupy three battlegrounds, opponent also loses 1 Force). [Immune to Alter.]");
        setTextState(new TextState("209_43", "PC-E1",
                "PC card image, 1 November 2018",
                LocalDate.of(2018, 11, 1), LocalDate.of(2020, 5, 12)));
    }

    @Override
    protected boolean mayDeploySiteFromReserveDeck(SwccgGame game, String playerId, PhysicalCard self, int gameTextSourceCardId, GameTextActionId gameTextActionId) {
        return true;
    }

    @Override
    protected int siteCost() {
        return 2;
    }

    @Override
    protected Filter siteFilter() {
        return Filters.Coruscant_Imperial_Square;
    }

    @Override
    protected String siteText() {
        return "Imperial Square";
    }

    @Override
    protected boolean forceLossDuringYourTurnOnly() {
        return true;
    }
}
