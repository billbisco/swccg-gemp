package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeTargetedByModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.AboutToLeaveTableResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_11o1 (docs/legacy-versions.md "Text states")
 * <p>
 * R2-D2 & C-3PO with the errata of 20 April 2016: the player may relocate them (not required), only when Stolen Data
 * Tapes is deployed on them, and only while active; also immune to Firepower.
 */
public class Card203_011o1 extends Card203_011 {
    public Card203_011o1() {
        setGameText("If about to leave table (even from Overwhelmed) from Tatooine system and Stolen Data Tapes deployed on this character, may instead be relocated to Dune Sea. Immune to A Gift, Firepower, devices, and opponent's Interrupts.");
        setTextState(new TextState("203_11", "PC-E1",
                "Players Committee errata, 20 April 2016; PC card image uploaded by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2016, 4, 20), LocalDate.of(2022, 10, 8)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ImmuneToTitleModifier(self, Title.A_Gift));
        modifiers.add(new ImmuneToTitleModifier(self, Title.Firepower));
        modifiers.add(new MayNotBeTargetedByModifier(self, Filters.device));
        modifiers.add(new MayNotBeTargetedByModifier(self, Filters.and(Filters.opponents(self), Filters.Interrupt)));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggersWhenInactiveInPlay(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isAboutToLeaveTable(game, effectResult, self)
                && GameConditions.isAtLocation(game, self, Filters.Tatooine_system)
                && isStolenDataTapesDeployedOnThem(game, (AboutToLeaveTableResult) effectResult, self)) {
            PhysicalCard duneSea = Filters.findFirstFromTopLocationsOnTable(game, Filters.and(Filters.Dune_Sea, Filters.locationCanBeRelocatedTo(self, false, false, true, 0, false, true)));
            if (duneSea != null) {
                final AboutToLeaveTableResult result = (AboutToLeaveTableResult) effectResult;

                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
                action.setText("Relocate to Dune Sea");
                action.setActionMsg("Relocate " + GameUtils.getCardLink(self) + " to " + GameUtils.getCardLink(duneSea));
                action.addAnimationGroup(duneSea);
                // Perform result(s)
                action.appendEffect(
                        new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                result.getPreventableCardEffect().preventEffectOnCard(self);
                                for (PhysicalCard attachedCards : game.getGameState().getAllAttachedRecursively(self)) {
                                    result.getPreventableCardEffect().preventEffectOnCard(attachedCards);
                                }
                            }
                        });
                action.appendEffect(
                        new RelocateBetweenLocationsEffect(action, self, duneSea));
                return Collections.singletonList(action);
            }
        }
        return null;
    }

    /**
     * Stolen Data Tapes must relocate to Dune Sea when they leave table with this character, and that required action
     * comes before this optional one: tapes this same effect has just sent to Dune Sea still count.
     */
    private static boolean isStolenDataTapesDeployedOnThem(SwccgGame game, AboutToLeaveTableResult result, PhysicalCard self) {
        if (GameConditions.hasAttached(game, self, Filters.Stolen_Data_Tapes))
            return true;
        PhysicalCard tapes = Filters.findFirstFromAllOnTable(game, Filters.and(Filters.Stolen_Data_Tapes, Filters.at(Filters.Dune_Sea)));
        return tapes != null && result.getPreventableCardEffect() != null
                && result.getPreventableCardEffect().isEffectOnCardPrevented(tapes);
    }
}
