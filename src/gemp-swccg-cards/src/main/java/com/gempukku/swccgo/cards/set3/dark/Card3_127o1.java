package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.cards.ReturnJustDeployedCardToHand;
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
 * Text state: o1 (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[I'd Just As Soon Kiss A Wookiee (Decipher Errata 1998)]].
 * It returns any card opponent just deployed except an Immediate Effect, and on opponent's next turn that card must be
 * redeployed, if possible, for free using the same target: a weapon on the same character, a character to the same location
 * (as printed: to the same location). The 2002 text names the cards and only lets the card deploy for free.
 */
public class Card3_127o1 extends Card3_127o {
    public Card3_127o1() {
        super();
        setGameText("If opponent just deployed a card (except an Immediate Effect), use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, if possible, opponent must redeploy that card (for free) using same target(s).");
        setTextState(new TextState("3_127", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        return ReturnJustDeployedCardToHand.getActions(playerId, game, effectResult, self, Filters.not(Filters.Immediate_Effect), true);
    }
}
