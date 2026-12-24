package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.cards.AbstractLostInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.MayNotUseAbilityTowardDrawingBattleDestinyUntilEndOfTurnEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Cloud City
 * Type: Interrupt
 * Subtype: Lost
 * Title: Brief Loss Of Control
 */
public class Card5_133 extends AbstractLostInterrupt {
    public Card5_133() {
        super(Side.DARK, 3, "Brief Loss Of Control", Uniqueness.UNIQUE, ExpansionSet.CLOUD_CITY, Rarity.R);
        setLore("Eliciting fear from the opponent gives the dark side a powerful advantage.");
        setGameText("Just after the weapons phase of a battle, use 2 Force to cause each player to target one of that player's characters involved in the battle. Target characters cannot apply their ability toward drawing battle destiny this turn.");
        addIcons(Icon.CLOUD_CITY);
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self) {
        // Check condition(s)
        if (TriggerConditions.justAfterWeaponsSegmentOfBattle(game, effectResult)
                && GameConditions.canUseForceToPlayInterrupt(game, playerId, self, 2)
                && GameConditions.canTarget(game, self, charactersInBattle(playerId))
                && GameConditions.canTarget(game, self, Filters.and(Filters.opponents(self), Filters.character, Filters.participatingInBattle))) {

            // Each player in the battle who has a character there
            BattleSides sides = game.getGameState().getBattleState().getSides();
            List<String> players = new LinkedList<String>();
            players.add(playerId);
            for (String player : sides == null ? Collections.singletonList(game.getOpponent(playerId)) : sides.getPlayers()) {
                if (!player.equals(playerId) && GameConditions.canTarget(game, self, charactersInBattle(player)))
                    players.add(player);
            }

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Target characters");
            // Choose target(s)
            eachPlayerTargets(action, playerId, players, new LinkedList<Integer>(), new LinkedList<PhysicalCard>());
            return Collections.singletonList(action);
        }
        return null;
    }

    private static Filter charactersInBattle(String playerId) {
        return Filters.and(Filters.owner(playerId), Filters.character, Filters.participatingInBattle);
    }

    /** Asks the next player who has not targeted a character, then goes on with the action. */
    private static void eachPlayerTargets(final PlayInterruptAction action, final String playerId, final List<String> players, final List<Integer> targetGroupIds, final List<PhysicalCard> characters) {
        final String player = players.get(characters.size());
        action.appendTargeting(
                new TargetCardOnTableEffect(action, player, "Choose character to not apply ability toward drawing battle destiny", charactersInBattle(player)) {
                    @Override
                    protected void cardTargeted(final int targetGroupId, PhysicalCard character) {
                        // After this point do not allow action to be aborted
                        action.setAllowAbort(false);
                        targetGroupIds.add(targetGroupId);
                        characters.add(character);
                        if (characters.size() < players.size()) {
                            eachPlayerTargets(action, playerId, players, targetGroupIds, characters);
                            return;
                        }
                        action.addAnimationGroup(characters);
                        // Pay cost(s)
                        action.appendCost(
                                new UseForceEffect(action, playerId, 2));
                        // Allow response(s)
                        action.allowResponses("Prevent " + GameUtils.getAppendedNames(characters) + " from applying ability toward drawing battle destiny",
                                new RespondablePlayCardEffect(action) {
                                    @Override
                                    protected void performActionResults(Action targetingAction) {
                                        // Get the targeted card(s) from the action using the targetGroupId.
                                        // This needs to be done in case the target(s) were changed during the responses.
                                        List<PhysicalCard> finalTargets = new LinkedList<PhysicalCard>();
                                        for (int targetGroupId : targetGroupIds)
                                            finalTargets.add(targetingAction.getPrimaryTargetCard(targetGroupId));

                                        // Perform result(s)
                                        action.appendEffect(
                                                new MayNotUseAbilityTowardDrawingBattleDestinyUntilEndOfTurnEffect(action, finalTargets));
                                    }
                                }
                        );
                    }
                }
        );
    }
}
