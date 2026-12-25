package com.gempukku.swccgo.cards.set3.dark;

<<<<<<< HEAD
import com.gempukku.swccgo.cards.ReturnJustDeployedCardToHand;
=======
import com.gempukku.swccgo.cards.ReturnToHandAndRedeploy;
>>>>>>> vp/dp6
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Hoth
 * Title: I'd Just As Soon Kiss A Wookiee
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it returns any card opponent just deployed (the current card, Card3_127, names characters, starships,
 * vehicles, weapons and devices), and on opponent's next turn that same card must be deployed, if possible, to the
 * same location for free; the current card only lets it, or a card of the same title, deploy for free. {@link
 * ReturnToHandAndRedeploy} explains how each part of the text is played. Its twin, It Can Wait (Card3_044o), plays
 * the same.
 */
public class Card3_127o extends Card3_127 {
    public Card3_127o() {
        super();
        setGameText("If opponent just deployed a card, use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, that card must be deployed (if possible) to same location (for free).");
        setTextState(new TextState("3_127", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
<<<<<<< HEAD
        return ReturnJustDeployedCardToHand.getActions(playerId, game, effectResult, self, Filters.any, false);
=======
        return ReturnToHandAndRedeploy.getActions(playerId, game, effectResult, self, Filters.any, false);
>>>>>>> vp/dp6
    }
}
