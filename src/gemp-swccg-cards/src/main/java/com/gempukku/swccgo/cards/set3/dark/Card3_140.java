package com.gempukku.swccgo.cards.set3.dark;

import java.util.LinkedList;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.cards.AbstractUsedInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.LoseCardsFromTableEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.GuiUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Hoth
 * Type: Interrupt
 * Subtype: Used
 * Title: Walker Barrage
 */
public class Card3_140 extends AbstractUsedInterrupt {
    public Card3_140() {
        super(Side.DARK, 5, Title.Walker_Barrage, Uniqueness.UNRESTRICTED, ExpansionSet.HOTH, Rarity.U1);
        setLore("Before an AT-AT's troops can disembark to engage the enemy, the walker must first destroy the Rebel traitors' defensive emplacements.");
        setGameText("If you have a piloted AT-AT present at a site, target opponent's artillery weapon at same or adjacent exterior site. Draw destiny. Target lost if destiny +1 > forfeit. Also, one opponent's character at same site as target (random selection) lost if destiny +1 > 6.");
        addIcons(Icon.HOTH);
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        final TargetingReason targetingReason = TargetingReason.TO_BE_LOST;
        Filter atatFilter = Filters.and(Filters.your(self), Filters.piloted, Filters.AT_AT, getAtAtLocationFilter(self, Filters.and(getArtilleryWeaponFilter(self), Filters.canBeTargetedBy(self, TargetingReason.TO_BE_LOST))));

        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>();

        // Check condition(s)
        if (GameConditions.canTarget(game, self, targetingReason, atatFilter)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Target artillery weapon");
            // Choose target(s)
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose AT-AT", atatFilter) {
                        @Override
                        protected void cardTargeted(final int targetGroupId1, final PhysicalCard atat) {
                            Filter weaponFilter = Filters.and(getArtilleryWeaponFilter(self), Filters.at(Filters.and(Filters.exterior_site, Filters.sameOrAdjacentSite(atat))));
                            // Choose target(s)
                            action.appendTargeting(
                                    new TargetCardOnTableEffect(action, playerId, "Choose artillery weapon", targetingReason, weaponFilter) {
                                        @Override
                                        protected void cardTargeted(final int targetGroupId2, PhysicalCard targetedCard) {
                                            action.addAnimationGroup(atat);
                                            action.addAnimationGroup(targetedCard);
                                            // Allow response(s)
                                            action.allowResponses("Make " + GameUtils.getCardLink(targetedCard) + " lost while targeting " + GameUtils.getCardLink(atat),
                                                    new RespondablePlayCardEffect(action) {
                                                        @Override
                                                        protected void performActionResults(Action targetingAction) {
                                                            // Get the targeted card(s) from the action using the targetGroupId.
                                                            // This needs to be done in case the target(s) were changed during the responses.
                                                            final PhysicalCard finalTarget = action.getPrimaryTargetCard(targetGroupId2);

                                                            // Perform result(s)
                                                            action.appendEffect(
                                                                    new DrawDestinyEffect(action, playerId) {
                                                                        @Override
                                                                        protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                                                                            GameState gameState = game.getGameState();
                                                                            ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

                                                                            float forfeit = modifiersQuerying.getForfeit(gameState, finalTarget);
                                                                            gameState.sendMessage("Destiny: " + (totalDestiny != null ? GuiUtils.formatAsString(totalDestiny) : 0));
                                                                            float totalToCheck = modifiersQuerying.getCalculationTotal(gameState, self, (totalDestiny != null ? totalDestiny : 0) + 1);
                                                                            gameState.sendMessage("Total: " + GuiUtils.formatAsString(totalToCheck));
                                                                            gameState.sendMessage("Forfeit: " + GuiUtils.formatAsString(forfeit));

                                                                            // The two results are independent: "Also, one opponent's character at same site as target
                                                                            // (random selection) lost if destiny +1 > 6"
                                                                            List<PhysicalCard> cardsToLose = new LinkedList<PhysicalCard>();
                                                                            if (totalDestiny != null && totalToCheck > forfeit) {
                                                                                gameState.sendMessage("Result: Succeeded");
                                                                                cardsToLose.add(finalTarget);
                                                                            }
                                                                            else {
                                                                                gameState.sendMessage("Result: Failed");
                                                                            }
                                                                            if (totalDestiny != null && totalToCheck > 6) {
                                                                                        boolean noJedi = Filters.and(Filters.hasGameTextModification(ModifyGameTextType.LEGACY__WALKER_BARRAGE__NEED_NOT_TARGET_WEAPON),
                                                                                                Filters.atSameSite(finalTarget)).accepts(game, atat);
                                                                                Collection<PhysicalCard> characters = Filters.filterActive(game, self, Filters.and(Filters.opponents(self), Filters.character, Filters.atSameSite(finalTarget), noJedi ? Filters.not(Filters.Jedi) : Filters.any));
                                                                                if (!characters.isEmpty()) {
                                                                                    PhysicalCard randomCharacter = GameUtils.getRandomCards(game, characters, 1).get(0);
                                                                                    gameState.sendMessage("Result: Random character " + GameUtils.getCardLink(randomCharacter) + " lost");
                                                                                    gameState.cardAffectsCard(playerId, self, randomCharacter);
                                                                                    cardsToLose.add(randomCharacter);
                                                                                }
                                                                            }
                                                                            if (!cardsToLose.isEmpty()) {
                                                                                action.appendEffect(
                                                                                        new LoseCardsFromTableEffect(action, cardsToLose));
                                                                            }
                                                                        }
                                                                    }
                                                            );
                                                        }
                                                    }
                                            );
                                        }
                                    }
                            );
                        }
                    }
            );
            actions.add(action);
        }

        // An AT-AT may let this be played without targeting a weapon
        final Filter noWeaponNeeded = Filters.hasGameTextModification(ModifyGameTextType.LEGACY__WALKER_BARRAGE__NEED_NOT_TARGET_WEAPON);
        Filter atatWithoutWeaponFilter = Filters.and(Filters.your(self), Filters.piloted, Filters.AT_AT, noWeaponNeeded, Filters.at(Filters.site),
                Filters.at(Filters.sameSiteAs(self, Filters.and(Filters.opponents(self), Filters.character, Filters.not(Filters.Jedi)))));
        if (GameConditions.canTarget(game, self, targetingReason, atatWithoutWeaponFilter)) {
            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Play without targeting a weapon");
            // Choose target(s)
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose AT-AT", atatWithoutWeaponFilter) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, final PhysicalCard atat) {
                            action.addAnimationGroup(atat);
                            // Allow response(s)
                            action.allowResponses("Make a random opponent's character lost while targeting " + GameUtils.getCardLink(atat),
                                    new RespondablePlayCardEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            final PhysicalCard finalAtat = action.getPrimaryTargetCard(targetGroupId);
                                            // Perform result(s)
                                            action.appendEffect(
                                                    new DrawDestinyEffect(action, playerId) {
                                                        @Override
                                                        protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                                                            GameState gameState = game.getGameState();
                                                            float totalToCheck = game.getModifiersQuerying().getCalculationTotal(gameState, self, (totalDestiny != null ? totalDestiny : 0) + 1);
                                                            gameState.sendMessage("Total: " + GuiUtils.formatAsString(totalToCheck));
                                                            Collection<PhysicalCard> characters = Filters.filterActive(game, self,
                                                                    Filters.and(Filters.opponents(self), Filters.character, Filters.not(Filters.Jedi), Filters.atSameSite(finalAtat)));
                                                            if (totalDestiny == null || totalToCheck <= 6 || characters.isEmpty()) {
                                                                gameState.sendMessage("Result: Failed");
                                                                return;
                                                            }
                                                            PhysicalCard randomCharacter = GameUtils.getRandomCards(game, characters, 1).get(0);
                                                            gameState.sendMessage("Result: Succeeded (random character " + GameUtils.getCardLink(randomCharacter) + " lost)");
                                                            gameState.cardAffectsCard(playerId, self, randomCharacter);
                                                            action.appendEffect(
                                                                    new LoseCardFromTableEffect(action, randomCharacter));
                                                        }
                                                    });
                                        }
                                    });
                        }
                    });
            actions.add(action);
        }
        return actions;
    }

    /**
     * Gets the filter for where your AT-AT must be, given the filter for the artillery weapon.
     */
    protected Filter getAtAtLocationFilter(PhysicalCard self, Filter artilleryWeapon) {
        return Filters.presentAt(Filters.and(Filters.exterior_site, Filters.sameOrAdjacentSiteAs(self, artilleryWeapon)));
    }

    /**
     * Gets the filter for the artillery weapons that may be targeted.
     */
    protected Filter getArtilleryWeaponFilter(PhysicalCard self) {
        return Filters.and(Filters.opponents(self), Filters.artillery_weapon);
    }
}
