package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CancelForceDrainEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.PutCardFromHandOnForcePileEffect;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DrawCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Nizuc Bek (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Each Force drain at a non-battleground lets you draw or retrieve.
 */
public class Card1108_042o extends Card1108_042 {
    public Card1108_042o() {
        super();
        setGameText("Each time opponent Force drains at a non-battleground, you may draw one card from your Reserve Deck or retrieve 1 Force. Once per turn, you may [download] an Effect with \"matching\" in its game text or place Juri Juice from hand on top of your Force Pile to cancel a Force drain.");
        setTextState(new TextState("1108_42", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.forceDrainInitiatedBy(game, effectResult, game.getOpponent(playerId), Filters.non_battleground_location) && GameConditions.hasReserveDeck(game, playerId)) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Draw top card of Reserve Deck");
            action1.appendEffect(
                    new DrawCardIntoHandFromReserveDeckEffect(action1, playerId));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (TriggerConditions.forceDrainInitiatedBy(game, effectResult, game.getOpponent(playerId), Filters.non_battleground_location)) {
            final OptionalGameTextTriggerAction action2 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Retrieve 1 Force");
            action2.appendEffect(
                    new RetrieveForceEffect(action2, playerId, 1));
            actions.add(action2);
        }
        GameTextActionId id3 = GameTextActionId.OTHER_CARD_ACTION_3;
        if (oneOfTheTwo(playerId, game, self, gameTextSourceCardId)
                && TriggerConditions.forceDrainInitiated(game, effectResult) && GameConditions.canCancelForceDrain(game, self) && GameConditions.hasInHand(game, playerId, Filters.title(Title.Juri_Juice))) {
            final OptionalGameTextTriggerAction action3 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id3);
            action3.setText("Place Juri Juice on Force Pile to cancel Force drain");
            action3.appendUsage(
                    new OncePerTurnEffect(action3));
            action3.appendCost(
                    new PutCardFromHandOnForcePileEffect(action3, playerId, Filters.title(Title.Juri_Juice), false));
            action3.appendEffect(
                    new CancelForceDrainEffect(action3));
            actions.add(action3);
        }
        return actions;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId id4 = GameTextActionId.EARLIER_VERSION__SEARCH_4;
        if (oneOfTheTwo(playerId, game, self, gameTextSourceCardId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, id4)) {
            final TopLevelGameTextAction action4 = new TopLevelGameTextAction(self, gameTextSourceCardId, id4);
            action4.setText("Deploy an Effect with 'matching' in game text from Reserve Deck");
            action4.appendUsage(
                    new OncePerTurnEffect(action4));
            action4.appendEffect(
                    new DeployCardFromReserveDeckEffect(action4, Filters.and(Filters.Effect, Filters.gameTextContains("matching")), true));
            actions.add(action4);
        }
        return actions;
    }

    /** "Once per turn, you may [download] an Effect ... or place Juri Juice from hand": one of the two each turn */
    private static boolean oneOfTheTwo(String playerId, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        return GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_3)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.EARLIER_VERSION__SEARCH_4);
    }
}
