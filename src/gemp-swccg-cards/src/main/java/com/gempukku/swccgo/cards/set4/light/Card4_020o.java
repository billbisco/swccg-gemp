package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.RecirculateEffect;
import com.gempukku.swccgo.logic.modifiers.querying.Piles;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Dagobah
 * Title: Descent Into The Dark
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it may deploy during either player's turn, and it stays on table: whenever any player places cards in
 * a Used Pile, those cards are immediately re-circulated. Decipher's Glossary Supplement (29 January 2002) limited
 * it to your turn and cancels it at the next card placed in a Used Pile (the current card, Card4_020).
 */
public class Card4_020o extends Card4_020 {
    public Card4_020o() {
        super();
        setGameText("If either player just placed a card in a Used Pile, deploy on table. All Used Piles are immediately re-circulated. When any player places one or more cards in a Used Pile, those cards are immediately re-circulated.");
        setTextState(new TextState("4_20", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected boolean mayDeployNow(SwccgGame game, String playerId) {
        return true;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.justDeployed(game, effectResult, self)
                || justPlacedCardInAUsedPile(game, effectResult)) {

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
            action.setSingletonTrigger(true);
            action.setText("Re-circulate Used Piles");
            action.setActionMsg("Re-circulate all Used Piles");
            // Perform result(s)
            // Used Piles are empty between cards, so this is the cards just placed there
            action.appendEffect(
                    new RecirculateEffect(action, self.getOwner()));
            action.appendEffect(
                    new RecirculateEffect(action, game.getOpponent(self.getOwner())));
            return Collections.singletonList(action);
        }
        return null;
    }
}
