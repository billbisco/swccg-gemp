package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PutCardFromHandOnLostPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Cane Adiss (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Also once each turn when opponent retrieves Force.
 */
public class Card1108_029o extends Card1108_029 {
    public Card1108_029o() {
        super();
        setGameText("If opponent just Force drained at a non-battleground location (or at any location for more than 3 Force), deploy on that location. Each time opponent Force drains at same or related location, or, once per turn when they retrieve Force, they must first place a card from hand into their Lost Pile. [Immune to Control]");
        setTextState(new TextState("1108_29", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.forceDrainInitiatedBy(game, effectResult, opponent, Filters.sameOrRelatedLocation(self)) && GameConditions.hasHand(game, opponent)) {
            final RequiredGameTextTriggerAction action1 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Opponent places a card from hand in Lost Pile");
            action1.appendEffect(
                    new PutCardFromHandOnLostPileEffect(action1, opponent));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id2)
                && TriggerConditions.isAboutToRetrieveForce(game, effectResult, opponent) && GameConditions.hasHand(game, opponent)) {
            final RequiredGameTextTriggerAction action2 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Opponent places a card from hand in Lost Pile");
            action2.appendUsage(
                    new OncePerTurnEffect(action2));
            action2.appendEffect(
                    new PutCardFromHandOnLostPileEffect(action2, opponent));
            actions.add(action2);
        }
        return actions;
    }
}
