package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.cards.AbstractUsedInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 3
 * Type: Interrupt
 * Subtype: Used
 * Title: Outflank
 */
public class Card1230_046 extends AbstractUsedInterrupt {
    public Card1230_046() {
        this(ExpansionSet.VIRTUAL_BLOCK_3);
    }

    /** For the Original Virtual printing, which prints the same text. */
    protected Card1230_046(ExpansionSet expansionSet) {
        super(Side.DARK, 6, Title.Outflank, Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("Commander Igar's defense of Endor called for the use of speeder bikes to harass any attacking Rebels.");
        setGameText("If opponent just initiated battle at a site where their total power is greater than yours, may use 1 Force (or cause opponent to use 1 Force) to relocate one of your characters or vehicles to that site from a related location.");
        addIcons(Icon.ENDOR);
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self) {
        final String opponent = game.getOpponent(playerId);
        if (TriggerConditions.battleInitiatedAt(game, effectResult, opponent, Filters.site)
                && GameConditions.isDuringBattleAt(game, Filters.site)) {
            PhysicalCard battleLocation = game.getGameState().getBattleLocation();
            float theirPower = game.getModifiersQuerying().getTotalPowerAtLocation(game.getGameState(), battleLocation, opponent, false, false);
            float yourPower = game.getModifiersQuerying().getTotalPowerAtLocation(game.getGameState(), battleLocation, playerId, false, false);
            if (theirPower > yourPower) {
                Filter relocatable = Filters.and(Filters.your(self), Filters.or(Filters.character, Filters.vehicle), Filters.at(Filters.relatedLocationTo(self, Filters.sameCardId(battleLocation))),
                        Filters.canBeRelocatedToLocation(Filters.sameCardId(battleLocation), true, 0));
                if (GameConditions.canTarget(game, self, relocatable)
                        && (GameConditions.canUseForce(game, playerId, 1) || GameConditions.canUseForce(game, opponent, 1))) {
                    List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>();
                    for (String payingPlayer : new String[]{playerId, opponent}) {
                        if (GameConditions.canUseForce(game, payingPlayer, 1)) {
                            actions.add(getRelocateAction(game, self, relocatable, battleLocation, payingPlayer));
                        }
                    }
                    return actions;
                }
            }
        }
        return null;
    }

    private PlayInterruptAction getRelocateAction(final SwccgGame game, final PhysicalCard self, Filter relocatable, final PhysicalCard site, final String payingPlayer) {
        final String playerId = self.getOwner();
        final PlayInterruptAction action = new PlayInterruptAction(game, self);
        action.setText(payingPlayer.equals(playerId) ? "Use 1 Force to relocate card to battle" : "Make opponent use 1 Force to relocate card to battle");
        action.appendTargeting(
                new TargetCardOnTableEffect(action, playerId, "Choose character or vehicle to relocate", relocatable) {
                    @Override
                    protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                        action.addAnimationGroup(targetedCard);
                        action.appendCost(
                                new UseForceEffect(action, payingPlayer, 1));
                        action.allowResponses("Relocate " + GameUtils.getCardLink(targetedCard) + " to the battle",
                                new RespondablePlayCardEffect(action) {
                                    @Override
                                    protected void performActionResults(Action targetingAction) {
                                        PhysicalCard finalTarget = action.getPrimaryTargetCard(targetGroupId);
                                        action.appendEffect(
                                                new RelocateBetweenLocationsEffect(action, finalTarget, site));
                                    }
                                }
                        );
                    }
                });
        return action;
    }
}
