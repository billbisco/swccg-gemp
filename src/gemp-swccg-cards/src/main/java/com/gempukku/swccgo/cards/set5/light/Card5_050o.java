package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.InsteadOfFiringWeaponEffect;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.effects.ModifyPowerUntilEndOfTurnEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Cloud City
 * Title: Higher Ground
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the USED function makes the target your weapon would have fired at power -4: anything that weapon could be
 * fired at now (a character, creature or vehicle), instead of any one opponent's character present. The LOST function
 * cancels one of opponent's battle destiny draws before battle destiny is drawn, instead of one just drawn.
 */
public class Card5_050o extends Card5_050 {
    public Card5_050o() {
        super();
        setGameText("USED: During a battle at a site, instead of firing one of your character weapons at a target, cause that target to be power -4 until end of turn. LOST: During a battle at a site, before battle destiny is drawn, use 3 Force to cancel one battle destiny.");
        setTextState(new TextState("5_50", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>();
        PlayInterruptAction usedAction = getMakeWeaponTargetPowerMinus4Action(playerId, game, self);
        if (usedAction != null) {
            actions.add(usedAction);
        }
        PlayInterruptAction lostAction = getCancelBattleDestinyBeforeDrawnAction(playerId, game, self);
        if (lostAction != null) {
            actions.add(lostAction);
        }
        return actions;
    }

    private PlayInterruptAction getMakeWeaponTargetPowerMinus4Action(final String playerId, final SwccgGame game, final PhysicalCard self) {
        // Check condition(s)
        if (!GameConditions.isDuringBattleAt(game, Filters.site))
            return null;

        final Filter targetFilter = Filters.and(Filters.participatingInBattle, Filters.or(Filters.character, Filters.creature, Filters.vehicle, Filters.starship));
        Collection<PhysicalCard> weapons = Filters.filterActive(game, self,
                Filters.and(Filters.your(self), Filters.character_weapon_or_character_with_permanent_character_weapon, Filters.canBeFiredForFreeAt(self, 0, targetFilter)));
        if (weapons.isEmpty())
            return null;

        final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.USED);
        action.setText("USED: Make weapon's target power -4");
        // Choose target(s)
        action.appendTargeting(
                new ChooseCardOnTableEffect(action, playerId, "Choose character weapon", Filters.in(weapons)) {
                    @Override
                    protected void cardSelected(final PhysicalCard selectedCard) {
                        action.addAnimationGroup(selectedCard);
                        // As printed: only a target that this weapon could be fired at
                        List<PhysicalCard> targets = new LinkedList<PhysicalCard>();
                        for (PhysicalCard possibleTarget : Filters.filterActive(game, self, targetFilter)) {
                            if (Filters.canBeFiredForFreeAt(self, 0, Filters.sameCardId(possibleTarget)).accepts(game, selectedCard)) {
                                targets.add(possibleTarget);
                            }
                        }
                        action.appendTargeting(
                                new TargetCardOnTableEffect(action, playerId, "Choose target of that weapon", Filters.in(targets)) {
                                    @Override
                                    protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                                        action.addAnimationGroup(targetedCard);
                                        // Allow response(s)
                                        action.allowResponses("Make " + GameUtils.getCardLink(targetedCard) + " power -4, instead of firing " + GameUtils.getCardLink(selectedCard) + " at it,",
                                                new RespondablePlayCardEffect(action) {
                                                    @Override
                                                    protected void performActionResults(Action targetingAction) {
                                                        // Get the targeted card(s) from the action using the targetGroupId.
                                                        // This needs to be done in case the target(s) were changed during the responses.
                                                        PhysicalCard finalTarget = targetingAction.getPrimaryTargetCard(targetGroupId);

                                                        // Perform result(s)
                                                        action.appendEffect(
                                                                new InsteadOfFiringWeaponEffect(action, selectedCard,
                                                                        new ModifyPowerUntilEndOfTurnEffect(action, finalTarget, -4)));
                                                    }
                                                }
                                        );
                                    }
                                }
                        );
                    }
                }
        );
        return action;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        // As printed: one battle destiny is canceled before battle destiny is drawn, not a battle destiny just drawn
        return null;
    }

    /**
     * "During a battle at a site, before battle destiny is drawn, use 3 Force to cancel one battle destiny" (also printed
     * on End This Destructive Conflict).
     * @return the action, or null if it cannot be played now
     */
    public static PlayInterruptAction getCancelBattleDestinyBeforeDrawnAction(final String playerId, SwccgGame game, final PhysicalCard self) {
        final String opponent = game.getOpponent(playerId);

        // Check condition(s): only offered in the weapons segment, before battle destiny is drawn
        if (GameConditions.isDuringBattleAt(game, Filters.site)
                && game.getModifiersQuerying().getNumBattleDestinyDraws(game.getGameState(), opponent, false, false) > 0
                && GameConditions.canUseForceToPlayInterrupt(game, playerId, self, 3)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.LOST);
            action.setText("LOST: Cancel one battle destiny");
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerId, 3));
            // Allow response(s)
            action.allowResponses("Cancel one of opponent's battle destiny draws before it is drawn",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new AddUntilEndOfBattleModifierEffect(action,
                                            new AddsBattleDestinyModifier(self, -1, opponent, true),
                                            "Cancels one of " + opponent + "'s battle destiny draws"));
                        }
                    }
            );
            return action;
        }
        return null;
    }
}
