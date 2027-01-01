package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromUsedPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set 4: Rey
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card204_009o extends Card204_009 {
    public Card204_009o() {
        super();
        setGameText("[Pilot] 3. When deployed, may take any card from Used Pile into hand; reshuffle. Your total battle destiny here is +1. Once per turn, may draw bottom card of your Force Pile. Immune to attrition < 3 (< 6 if on Jakku).");
        setTextState(new TextState("204_9", "Printed",
                "PC card image by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.REY__CARD_FROM_USED_PILE;
        // Each time she is deployed (no once per game limit)
        if (TriggerConditions.justDeployed(game, effectResult, self)
                && GameConditions.canTakeCardsIntoHandFromUsedPile(game, playerId, self, gameTextActionId)) {
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Take card into hand from Used Pile");
            action.setActionMsg("Take any card into hand from Used Pile");
            action.appendEffect(
                    new TakeCardIntoHandFromUsedPileEffect(action, playerId, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
