package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerForceLossEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.LoseCardsFromTableEffect;
import com.gempukku.swccgo.logic.effects.ReduceForceLossEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.SuspendModifierEffectsModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 9
 * Type: Defensive Shield
 * Title: There Is Another
 * Text state: o (Printed, 8 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed [Death Star II] Luke is lost too, and the shield only reduces Force loss from Take Your
 * Father's Place by 1; attempts to cross Leia over are not reduced and opponent's Objective still makes opponent
 * lose Force (PC-E1, 12 December 2022).
 */
public class Card209_015o extends Card209_015 {
    public Card209_015o() {
        super();
        setGameText("Plays on Your Destiny unless Leia or Luke has been deployed this game (even as a captive). [Death Star II] Luke and We're The Bait are lost. Opponent's Objective and [Death Star II] Effects target Leia instead of Luke. Force loss from Take Your Father's Place is -1.");
        addIcons(Icon.REFLECTIONS_III);
        setTextState(new TextState("209_15", "Printed",
                "PC card image by 8 July 2018; same words on the image of 10 July 2022",
                LocalDate.of(2018, 7, 8), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, final int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<>();
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);

        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        // Check condition(s)
        // reduce light side force loss from Take Your Father's Place by 1
        if (TriggerConditions.isAboutToLoseForceFromCard(game, effectResult, playerId, Filters.Take_Your_Fathers_Place)
                && GameConditions.canReduceForceLoss(game)
                && GameConditions.isOncePerForceLoss(game, self, gameTextSourceCardId, gameTextActionId)) {

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Reduce Force loss by 1");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerForceLossEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new ReduceForceLossEffect(action, playerId, 1));
            actions.add(action);
        }

        gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_2;
        // reduce dark side force loss from Take Your Father's Place by 1
        if (TriggerConditions.isAboutToLoseForceFromCard(game, effectResult, opponent, Filters.Take_Your_Fathers_Place)
                && GameConditions.canReduceForceLoss(game)
                && GameConditions.isOncePerForceLoss(game, self, gameTextSourceCardId, gameTextActionId)) {

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Reduce Force loss by 1");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerForceLossEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new ReduceForceLossEffect(action, opponent, 1));
            actions.add(action);
        }

        gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_3;
        // [Death Star II] Luke and We're The Bait are lost.
        Filter toBeLost = Filters.or(Filters.Were_The_Bait, Filters.and(Filters.Luke, Icon.DEATH_STAR_II));
        if (game.getModifiersQuerying().hasGameTextModification(game.getGameState(), self, ModifyGameTextType.THERE_IS_ANOTHER__DOES_NOT_MAKE_REFII_LUKE_LOST))
            toBeLost = Filters.and(toBeLost, Filters.not(Filters.and(Icon.REFLECTIONS_II, Filters.Luke)));
        if (game.getModifiersQuerying().hasGameTextModification(game.getGameState(), self, ModifyGameTextType.THERE_IS_ANOTHER__DOES_NOT_MAKE_LUKE_LOST))
            toBeLost = Filters.and(toBeLost, Filters.not(Filters.Luke));

        if (TriggerConditions.isTableChanged(game, effectResult)) {
            Collection<PhysicalCard> lostCards = Filters.filterActive(game, self, toBeLost);

            if (!lostCards.isEmpty()) {
                final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
                action.setSingletonTrigger(true);
                action.setText("Make [Death Star II] Luke and We're The Bait lost");
                action.setActionMsg("Make " + GameUtils.getAppendedNames(lostCards) + " lost");

                // Perform result(s)
                action.appendEffect(
                        new LoseCardsFromTableEffect(action, lostCards));
                actions.add(action);
            }
        }

        return actions;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String player = self.getOwner();

        Filter ds2Filter = Filters.or(Filters.Bring_Him_Before_Me, Filters.Take_Your_Fathers_Place, Filters.Your_Destiny, Filters.Insignificant_Rebellion);

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new SuspendModifierEffectsModifier(self, Filters.Luke, ds2Filter));
        modifiers.add(new ModifyGameTextModifier(self, ds2Filter, ModifyGameTextType.BRING_HIM_BEFORE_ME__TARGETS_LEIA_INSTEAD_OF_LUKE));
        return modifiers;
    }
}
