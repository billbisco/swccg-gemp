package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHaveGameTextCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotMoveToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PoliticsModifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.GuiUtils;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: The Emperor (V)
 * Text state: o (Original Virtual Set 6 slip (31 December 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Instead of drawing destiny he may make the character defense value -4 until end of turn. Gains no Republic icon, but his game text may not be canceled at opponent's Senate.
 */
public class Card1106_046o extends Card1106_046 {
    public Card1106_046o() {
        super();
        setGameText("May not deploy or move to a site opponent occupies (except the Senate). Once per turn, may lose 1 Force to target character present at same site (free, if in a battle): character is defense value -4 until end of turn. OR Draw destiny. If destiny +1 > defense value, character lost. At opponent's senate, politics = 4 and game text may not be canceled.");
        setPolitics(0);
        setTextState(new TextState("1106_46", "Printed",
                "Original Virtual Set 6 slip (31 December 2003)",
                LocalDate.of(2003, 12, 31), LocalDate.of(2004, 1, 12)));
    }

    protected Filter siteHeMayNotEnter(SwccgGame game, PhysicalCard self) {
        return Filters.and(Filters.site, Filters.not(Filters.Galactic_Senate), Filters.occupies(game.getOpponent(self.getOwner())));
    }

    @Override
    protected List<Modifier> getGameTextWhileInPlayEvenIfGameTextCanceledModifiers(SwccgGame game, PhysicalCard self) {
        return null; // "may not", not "never": only while his game text is active
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotMoveToLocationModifier(self, siteHeMayNotEnter(game, self)));
        Condition atOpponentsSenate = new AtCondition(self, Filters.and(Filters.opponents(self), Filters.Galactic_Senate));
        modifiers.add(new PoliticsModifier(self, atOpponentsSenate, 4));
        modifiers.add(new MayNotHaveGameTextCanceledModifier(self, atOpponentsSenate));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__THE_EMPEROR_V__TARGET_CHARACTER;
        TargetingReason targetingReason = TargetingReason.TO_BE_LOST;
        Filter targetFilter = Filters.and(Filters.character, Filters.presentWith(self), Filters.canBeTargetedBy(self, targetingReason));

        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canTarget(game, self, targetingReason, targetFilter)) {
            final boolean freeInBattle = GameConditions.isDuringBattle(game) && Filters.participatingInBattle.accepts(game, self);
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Target a character present");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose character", targetingReason, targetFilter) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                            action.addAnimationGroup(targetedCard);
                            if (!freeInBattle) {
                                action.appendCost(
                                        new LoseForceEffect(action, playerId, 1));
                            }
                            action.allowResponses("Make " + GameUtils.getCardLink(targetedCard) + " lost",
                                    new RespondableEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            final PhysicalCard finalTarget = action.getPrimaryTargetCard(targetGroupId);
                                            action.appendEffect(
                                                    new DrawDestinyEffect(action, playerId) {
                                                        @Override
                                                        protected Collection<PhysicalCard> getGameTextAbilityManeuverOrDefenseValueTargeted() {
                                                            return Collections.singletonList(finalTarget);
                                                        }

                                                        @Override
                                                        protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                                                            GameState gameState = game.getGameState();
                                                            float defenseValue = game.getModifiersQuerying().getDefenseValue(gameState, finalTarget);
                                                            if (totalDestiny != null) {
                                                                gameState.sendMessage("Destiny: " + GuiUtils.formatAsString(totalDestiny));
                                                                gameState.sendMessage("Defense value: " + GuiUtils.formatAsString(defenseValue));
                                                                if ((totalDestiny + 1) > defenseValue) {
                                                                    gameState.sendMessage("Result: Succeeded");
                                                                    action.appendEffect(
                                                                            new LoseCardFromTableEffect(action, finalTarget));
                                                                }
                                                                else {
                                                                    gameState.sendMessage("Result: Failed");
                                                                }
                                                            }
                                                            else {
                                                                gameState.sendMessage("Result: Failed Destiny Draw.");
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
            List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
            actions.add(action);
            final TopLevelGameTextAction weaken = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            weaken.setText("Make character defense value -4");
            weaken.appendUsage(
                    new OncePerTurnEffect(weaken));
            weaken.appendTargeting(
                    new TargetCardOnTableEffect(weaken, playerId, "Choose character", Filters.and(Filters.character, Filters.presentWith(self))) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                            if (!freeInBattle) {
                                weaken.appendCost(
                                        new LoseForceEffect(weaken, playerId, 1));
                            }
                            weaken.addAnimationGroup(targetedCard);
                            weaken.allowResponses("Make " + GameUtils.getCardLink(targetedCard) + " defense value -4",
                                    new RespondableEffect(weaken) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            PhysicalCard finalTarget = weaken.getPrimaryTargetCard(targetGroupId);
                                            weaken.appendEffect(
                                                    new AddUntilEndOfTurnModifierEffect(weaken,
                                                            new DefenseValueModifier(self, Filters.sameCardId(finalTarget), -4),
                                                            "Makes " + GameUtils.getCardLink(finalTarget) + " defense value -4"));
                                        }
                                    });
                        }
                    });
            actions.add(weaken);
            return actions;
        }
        return null;
    }
}
