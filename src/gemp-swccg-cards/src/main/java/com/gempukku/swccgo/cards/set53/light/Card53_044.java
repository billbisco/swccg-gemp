package com.gempukku.swccgo.cards.set53.light;

import com.gempukku.swccgo.cards.ReturnToHandAndRedeploy;
import com.gempukku.swccgo.cards.set3.light.Card3_044;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Revised Hoth
 * Title: It Can Wait
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint, between the printed card (Card3_044o) and the current card (Card3_044). It returns any card
 * but an Immediate Effect, and on opponent's next turn that card must be deployed, if possible, for free "using
 * same target(s)": a card that was attached to another card must be deployed on that card again, not just at the
 * same location. {@link ReturnToHandAndRedeploy} explains how each part is played. For a Utinni Effect only the
 * card it deploys on is kept, not the card it targets. Its twin, I'd Just As Soon Kiss A Wookiee (Card53_127),
 * plays the same.
 */
public class Card53_044 extends Card3_044 {
    public Card53_044() {
        super();
        setGameText("If opponent just deployed a card (except an Immediate Effect), use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, if possible, opponent must redeploy that card (for free) using same target(s).");
        setTextState(new TextState("3_44", "Revised",
                "Revised Hoth reprint (Decipher, October 1998)",
                LocalDate.of(1998, 10, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        return ReturnToHandAndRedeploy.getActions(playerId, game, effectResult, self, Filters.not(Filters.Immediate_Effect), true);
    }
}
