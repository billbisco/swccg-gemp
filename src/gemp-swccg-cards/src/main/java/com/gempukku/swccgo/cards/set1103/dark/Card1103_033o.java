package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PutStackedCardsInUsedPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Title: Hem Dazon (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * The cards under him always go to Used Pile when he is lost, and also when he goes missing.
 */
public class Card1103_033o extends Card1103_033 {
    public Card1103_033o() {
        super();
        setGameText("Once during your deploy phase, may place 1 card from hand face down under Hem. Your total battle destiny here is +1 for each card under Hem. If Hem lost or missing, place cards underneath him in Used Pile. During your control phase, may place all cards underneath Hem in Used Pile.");
        setTextState(new TextState("1103_33", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if ((TriggerConditions.isAboutToBeLost(game, effectResult, self)
                || TriggerConditions.isAboutToBeForfeitedToLostPile(game, effectResult, self)
                || TriggerConditions.isAboutToGoMissing(game, effectResult, self))
                && GameConditions.hasStackedCards(game, self)) {
            Collection<PhysicalCard> cards = game.getGameState().getStackedCards(self);
            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Place cards under Hem in Used Pile");
            action.appendEffect(
                    new PutStackedCardsInUsedPileEffect(action, self.getOwner(), cards, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
