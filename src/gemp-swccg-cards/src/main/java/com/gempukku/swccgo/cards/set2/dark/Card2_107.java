package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.AbstractDroid;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.DuringBattleAtCondition;
import com.gempukku.swccgo.cards.conditions.UndercoverCondition;
import com.gempukku.swccgo.cards.evaluators.PowerEvaluator;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.StealCardToLocationEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalPowerModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Type: Character
 * Subtype: Droid
 * Title: U-3PO (Yoo-Threepio)
 */
public class Card2_107 extends AbstractDroid {
    public Card2_107() {
        super(Side.DARK, 3, 3, 1, 3, "U-3PO (Yoo-Threepio)", Uniqueness.UNIQUE, ExpansionSet.A_NEW_HOPE, Rarity.R1);
        setLore("This protocol droid served in the House of Alderaan's Diplomatic Corps. Imperials altered its programming for espionage, making the droid an unwitting spy for the Empire.");
        setGameText("Deploys only to a site as an Undercover spy. If Undercover at a battle, adds his power to Light Side. If U-3PO just had his 'cover broken,' Light Side may steal him.");
        addModelType(ModelType.PROTOCOL);
        addIcons(Icon.A_NEW_HOPE);
        addKeywords(Keyword.SPY);
        setDeploysAsUndercoverSpy(true);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        for (final String player : getPlayersHelped(game, self)) {
            modifiers.add(new TotalPowerModifier(self, Filters.battleLocation, new AndCondition(getAddsPowerCondition(self),
                    new DuringBattleAtCondition(Filters.sameLocation(self)), new Condition() {
                        @Override
                        public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                            BattleSides sides = gameState.getBattleState() == null ? null : gameState.getBattleState().getSides();
                            return sides == null || getSideHelped(gameState, sides, self).contains(player);
                        }
                    }),
                    new PowerEvaluator(self), player));
        }
        return modifiers;
    }

    /**
     * "Light Side" names a player only when there are two, one of each side. Otherwise it is who opposes the player who
     * deployed U-3PO, or that opponent when U-3PO was stolen.
     */
    private static List<String> getPlayersHelped(SwccgGame game, PhysicalCard self) {
        GameState gameState = game.getGameState();
        if (!gameState.isNamedByPlayer())
            return gameState.getPlayersOnSide(Side.LIGHT);
        return self.isStolen() ? Collections.singletonList(self.getOwner()) : gameState.getOpponents(self.getOwner());
    }

    /**
     * The side of the battle that U-3PO helps: against his player, or a partner of that player. When
     * neither fights it is Light Side against Dark Side, as printed; nobody when both sides are the same.
     */
    private static List<String> getSideHelped(GameState gameState, BattleSides sides, PhysicalCard self) {
        String owner = self.getOwner();
        if (self.isStolen())
            return sides.sideOf(owner);
        for (String player : sides.getPlayers()) {
            if (sides.isIn(owner) ? player.equals(owner) : gameState.arePartners(owner, player))
                return sides.enemiesOf(player);
        }
        String defender = sides.getDefenders().get(0);
        if (gameState.getSide(sides.getAttacker()) != gameState.getSide(defender))
            return gameState.getSide(defender) == Side.LIGHT ? sides.getDefenders() : sides.getAttackers();
        return Collections.emptyList();
    }

    /** Who may steal U-3PO: his player's opponents in the battle, otherwise the opponent who broke his cover. */
    private static List<String> getPlayersWhoMaySteal(SwccgGame game, EffectResult effectResult, PhysicalCard self) {
        GameState gameState = game.getGameState();
        String owner = self.getOwner();
        if (!gameState.isNamedByPlayer())
            return game.getLightPlayer().equals(owner) ? Collections.<String>emptyList() : Collections.singletonList(game.getLightPlayer());
        if (self.isStolen())
            return Collections.emptyList();
        if (gameState.getSeatsInPlay() == null)
            return Collections.singletonList(game.getOpponent(owner));
        BattleSides sides = gameState.getBattleState() == null ? null : gameState.getBattleState().getSides();
        if (sides != null) {
            List<String> players = new LinkedList<String>(sides.isIn(owner) ? sides.enemiesOf(owner) : sides.getPlayers());
            players.removeIf(player -> !gameState.areOpponents(owner, player));
            if (!players.isEmpty())
                return players;
        }
        String brokenBy = effectResult.getPerformingPlayerId();
        return Collections.singletonList(brokenBy != null && gameState.areOpponents(owner, brokenBy) ? brokenBy : gameState.getOpponents(owner).get(0));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.coverBroken(game, effectResult, self)
                && GameConditions.canSteal(game, self)) {
            List<String> players = getPlayersWhoMaySteal(game, effectResult, self);
            if (!players.isEmpty()) {
                final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setText("Choose whether to 'steal'");
                askToSteal(action, game, self, players);
                return Collections.singletonList(action);
            }
        }
        return null;
    }

    /** Asks the first of these players; whoever says no leaves it to the next. */
    private static void askToSteal(final RequiredGameTextTriggerAction action, final SwccgGame game, final PhysicalCard self, final List<String> players) {
        final String player = players.get(0);
        // This is the player attempting to steal U-3PO
        action.setPerformingPlayer(player);
        // Choose target(s)
        action.appendTargeting(
                new PlayoutDecisionEffect(action, player,
                        new YesNoDecision("Do you want to 'steal' " + GameUtils.getCardLink(self) + "?") {
                            @Override
                            protected void yes() {
                                game.getGameState().sendMessage(player + " chooses to 'steal' " + GameUtils.getCardLink(self));
                                action.appendTargeting(
                                        new TargetCardOnTableEffect(action, player, "Target " + GameUtils.getCardLink(self) + " to be stolen", TargetingReason.TO_BE_STOLEN, self) {
                                            @Override
                                            protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                                                action.addAnimationGroup(targetedCard);
                                                // Allow response(s)
                                                action.allowResponses("Steal " + GameUtils.getCardLink(targetedCard),
                                                        new RespondableEffect(action) {
                                                            @Override
                                                            protected void performActionResults(Action targetingAction) {
                                                                // Get the targeted card(s) from the action using the targetGroupId.
                                                                // This needs to be done in case the target(s) were changed during the responses.
                                                                final PhysicalCard cardToSteal = action.getPrimaryTargetCard(targetGroupId);

                                                                // Perform result(s)
                                                                action.appendEffect(
                                                                        new StealCardToLocationEffect(action, player, cardToSteal));
                                                            }
                                                        }
                                                );
                                            }
                                        }
                                );
                            }

                            @Override
                            protected void no() {
                                game.getGameState().sendMessage(player + " chooses not to 'steal' " + GameUtils.getCardLink(self));
                                if (players.size() > 1)
                                    askToSteal(action, game, self, players.subList(1, players.size()));
                            }
                        }
                )
        );
    }

    /** When his power is added to Light Side: while Undercover (overridden by the printed text state). */
    protected Condition getAddsPowerCondition(PhysicalCard self) {
        return new UndercoverCondition(self);
    }
}
