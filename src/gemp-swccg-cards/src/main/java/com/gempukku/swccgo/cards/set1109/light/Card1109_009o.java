package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerBattleEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.PlayInterruptFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: General Solo (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * For the 1 Force both players may activate up to 2 Force instead.
 */
public class Card1109_009o extends Card1109_009 {
    public Card1109_009o() {
        super();
        setGameText("[Pilot] 3. Once per battle, may use 1 Force: play one Interrupt from your Reserve Deck (then place that card out of play), OR both players may activate up to 2 Force. Once per turn, you may [upload] any one non-Interrupt card with \"door\" in game text.");
        setTextState(new TextState("1109_9", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();

        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__GENERAL_SOLO_V__PLAY_INTERRUPT;

        if (GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.isInBattle(game, self)
                && GameConditions.canUseForce(game, playerId, 1)
                && GameConditions.canPlayInterruptFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Play an Interrupt from Reserve Deck");
            action.appendUsage(
                    new OncePerBattleEffect(action));
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            action.appendEffect(
                    new PlayInterruptFromReserveDeckEffect(action, true, true));
            actions.add(action);
        }

        if (GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.isInBattle(game, self)
                && GameConditions.canUseForce(game, playerId, 1)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Both players may activate up to 2 Force");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerBattleEffect(action));
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            // Perform result(s)
            for (final String player : new String[]{playerId, game.getOpponent(playerId)}) {
                final int most = Math.min(2, game.getGameState().getReserveDeckSize(player));
                if (most > 0)
                    action.appendEffect(
                            new PlayoutDecisionEffect(action, player,
                                    new IntegerAwaitingDecision("Choose Force to activate", 0, most, most) {
                                        @Override
                                        public void decisionMade(int amount) throws DecisionResultInvalidException {
                                            if (amount > 0)
                                                action.appendEffect(
                                                        new ActivateForceEffect(action, player, amount));
                                        }
                                    }));
            }
            actions.add(action);
        }

        gameTextActionId = GameTextActionId.LEGACY__GENERAL_SOLO_V__TAKE_DOOR;

        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Take card into hand from Reserve Deck");
            action.setActionMsg("Take a non-Interrupt card with 'door' in game text into hand from Reserve Deck");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.and(Filters.non_Interrupt, Filters.or(Filters.gameTextContains("door"), Filters.gameTextContains("doors"))), true));
            actions.add(action);
        }

        return actions;
    }
}
