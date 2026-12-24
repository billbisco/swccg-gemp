package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.cards.AbstractUsedInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.effects.FindMissingCharacterEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.TotalBattleDestinyModifier;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 3
 * Type: Interrupt
 * Subtype: Used
 * Title: Scout Recon
 * Text: PC-E3, the Virtual Cards Master List (2013-04-27; the PC card image, PC-E2, came first), which repeats the 2009 release-sheet words; the PC website
 * card-list text (PC-E1, 2012, the +3 only at a site) is version 2230_1047 (Bill 2026-11-11).
 */
public class Card1230_047 extends AbstractUsedInterrupt {
    public Card1230_047() {
        super(Side.DARK, 6, Title.Scout_Recon, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_BLOCK_3, Rarity.V);
        setVirtualSuffix(true);
        setLore("Familiarity with native terrain is essential to a scout garrison. Imperial command can also put this type of information to effective use.");
        setGameText("Find one of your missing characters. OR During battle, activate 1 Force for each of your scouts participating. OR During battle, if your Imperial with opponent's alien, your total battle destiny is +3.");
        addIcons(Icon.ENDOR);
    }

    /** Master List (PC-E3) and the 2009 sheet: "During battle, if your Imperial with opponent's alien" at any battle location (the card list, 2230_1047, needs a site). */
    protected Filter battleDestinyBonusLocation() {
        return Filters.location;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>();
        Filter missingFilter = Filters.and(Filters.your(self), Filters.missing, Filters.character);
        if (GameConditions.canTarget(game, self, SpotOverride.INCLUDE_MISSING, missingFilter)) {
            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Find a missing character");
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose missing character", SpotOverride.INCLUDE_MISSING, missingFilter) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                            action.addAnimationGroup(targetedCard);
                            action.allowResponses("Find " + GameUtils.getCardLink(targetedCard),
                                    new RespondablePlayCardEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            PhysicalCard finalTarget = action.getPrimaryTargetCard(targetGroupId);
                                            action.appendEffect(
                                                    new FindMissingCharacterEffect(action, finalTarget, false));
                                        }
                                    }
                            );
                        }
                    }
            );
            actions.add(action);
        }

        if (GameConditions.isDuringBattleWithParticipant(game, Filters.and(Filters.your(self), Filters.scout))) {
            final int scouts = Filters.countActive(game, self, Filters.and(Filters.your(self), Filters.scout, Filters.participatingInBattle));
            if (scouts > 0 && GameConditions.canActivateForce(game, playerId)) {
                final PlayInterruptAction action = new PlayInterruptAction(game, self);
                action.setText("Activate " + scouts + " Force");
                action.allowResponses(
                        new RespondablePlayCardEffect(action) {
                            @Override
                            protected void performActionResults(Action targetingAction) {
                                action.appendEffect(
                                        new ActivateForceEffect(action, playerId, scouts));
                            }
                        }
                );
                actions.add(action);
            }
        }

        if (GameConditions.isDuringBattleAt(game, battleDestinyBonusLocation())
                && GameConditions.isDuringBattleWithParticipant(game, Filters.and(Filters.your(self), Filters.Imperial))
                && GameConditions.isDuringBattleWithParticipant(game, Filters.and(Filters.opponents(self), Filters.alien))) {
            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Add 3 to total battle destiny");
            action.allowResponses(
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(
                                    new AddUntilEndOfBattleModifierEffect(action,
                                            new TotalBattleDestinyModifier(self, 3, playerId),
                                            "Add 3 to total battle destiny"));
                        }
                    }
            );
            actions.add(action);
        }
        return actions;
    }
}
