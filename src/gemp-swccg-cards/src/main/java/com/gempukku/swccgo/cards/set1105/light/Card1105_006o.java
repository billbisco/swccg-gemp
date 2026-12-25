package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.PlaceCardInUsedPileFromTableEffect;
import com.gempukku.swccgo.logic.effects.PutCardFromLostPileInUsedPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Flash Of Insight (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Puts the top card of your Lost Pile in your Used Pile instead of retrieving 1 Force.
 */
public class Card1105_006o extends Card1105_006 {
    public Card1105_006o() {
        super();
        setGameText("Deploy on table. While this card on table, play with the top card of your Reserve Deck revealed. During your draw phase, place this Effect and top card of your Lost Pile in your Used Pile.");
        setTextState(new TextState("1105_6", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();

        // Check condition(s)
        if (GameConditions.isDuringYourPhase(game, playerId, Phase.DRAW)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId);
            action.setText("Place in Used Pile");
            action.setActionMsg("Place this Effect in Used Pile");
            // Perform result(s)
            action.appendEffect(
                    new PlaceCardInUsedPileFromTableEffect(action, self));
            if (GameConditions.hasLostPile(game, playerId)) {
                action.appendEffect(
                        new PutCardFromLostPileInUsedPileEffect(action, playerId, game.getGameState().getTopOfLostPile(playerId), false));
            }
            actions.add(action);

        }

        return actions;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();

        final String playerId = self.getOwner();

        // Check condition(s)
        if (TriggerConditions.isEndOfYourPhase(game, effectResult, Phase.DRAW, playerId)) {
            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);

            action.setText("Place in Used Pile");
            action.setActionMsg("Place this Effect in Used Pile");
            // Perform result(s)
            action.appendEffect(
                    new PlaceCardInUsedPileFromTableEffect(action, self));
            if (GameConditions.hasLostPile(game, playerId)) {
                action.appendEffect(
                        new PutCardFromLostPileInUsedPileEffect(action, playerId, game.getGameState().getTopOfLostPile(playerId), false));
            }
            actions.add(action);
        }

        return actions;
    }
}
