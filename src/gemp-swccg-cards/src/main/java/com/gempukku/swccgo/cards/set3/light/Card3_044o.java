package com.gempukku.swccgo.cards.set3.light;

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
 * Title: It Can Wait
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[It Can Wait]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it returns any deployed card (also Effects and other cards; not a location), and on the opponent's next turn that card
 * must be deployed, if possible, to same location for free: the opponent may do so during the turn, otherwise it is
 * deployed at the end of the deploy phase. The current text: only a character, starship, vehicle, weapon or device, and
 * it may deploy for free, anywhere.
 */
public class Card3_044o extends Card3_044 {
    public Card3_044o() {
        super();
        setGameText("If opponent just deployed a card, use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, that card must be deployed (if possible) to same location (for free).");
        setTextState(new TextState("3_44", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        return ReturnJustDeployedCardToHand.getActions(playerId, game, effectResult, self, Filters.any, false);
    }
}
