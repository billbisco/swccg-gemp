package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.CancelCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHavePowerReducedModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Death Squadron (V)
 * Text state: o (Original Virtual Set 4 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Also deploys on a Subjugated Planet; only Imperial-class Star Destroyers deploy -1.
 */
public class Card1104_034o extends Card1104_034 {
    public Card1104_034o() {
        super();
        setGameText("Deploy on a Rebel Base system or Subjugated Planet. Your Imperial-class Star Destroyers and Imperial pilots are deploy - 1 here. Cancels Haven here. While piloted by a unique (•) Imperial, your Star Destroyers may not have their power reduced. Canceled if opponent controls this location. (Immune to Rieekan.)[Immune to Alter]");
        addImmuneToCardTitle("General Carlist Rieekan");
        setTextState(new TextState("1104_34", "Printed",
                "Original Virtual Set 4 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.or(Filters.Rebel_Base_system, Filters.Subjugated_system);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        Filter here = Filters.here(self);
        Filter starDestroyerExceptExecutor = Filters.and(Filters.your(self), Filters.Imperial_class_Star_Destroyer);
        Filter imperialPilots = Filters.and(Filters.Imperial, Filters.pilot);
        Filter starDestroyerPilotedByUniqueImperial = Filters.and(Filters.your(self), Filters.Star_Destroyer, Filters.hasPiloting(self, Filters.and(Filters.unique, Filters.Imperial)));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.or(starDestroyerExceptExecutor, imperialPilots), -1, here));
        modifiers.add(new MayNotHavePowerReducedModifier(self, starDestroyerPilotedByUniqueImperial, playerId));
        modifiers.add(new MayNotHavePowerReducedModifier(self, starDestroyerPilotedByUniqueImperial, opponent));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        if (TriggerConditions.isTableChanged(game, effectResult)) {
            Filter havenHere = Filters.and(Filters.Haven, Filters.here(self));
            if (GameConditions.canTargetToCancel(game, self, havenHere)) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
                action.setSingletonTrigger(true);
                CancelCardActionBuilder.buildCancelCardAction(action, havenHere, Title.Haven);
                actions.add(action);
            }
            if (GameConditions.controls(game, game.getOpponent(self.getOwner()), Filters.here(self))) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
                action.setSingletonTrigger(true);
                action.setText("Cancel");
                action.setActionMsg("Cancel " + GameUtils.getCardLink(self));
                action.appendEffect(
                        new CancelCardOnTableEffect(action, self));
                actions.add(action);
            }
        }
        return actions;
    }
}
