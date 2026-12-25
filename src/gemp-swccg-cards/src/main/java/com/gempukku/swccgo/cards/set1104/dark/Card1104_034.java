package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHavePowerReducedModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 4: Battle Of Hoth
 * Type: Effect
 * Title: Death Squadron
 */
public class Card1104_034 extends AbstractNormalEffect {
    public Card1104_034() {
        super(Side.DARK, 3, PlayCardZoneOption.ATTACHED, Title.Death_Squadron, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_4, Rarity.V);
        setVirtualSuffix(true);
        setLore("'Make ready to land our troops beyond their energy field and deploy the fleet so that nothing gets off the system.'");
        setGameText("Deploy on a Rebel Base system. Star Destroyers (except Executor) and Imperial pilots deploy -1 here. While piloted by a unique (•) Imperial, Star Destroyers may not have their power reduced. Cancels Haven here. If opponent controls this system, this Effect lost. (Immune to Alter.)");
        addKeywords(Keyword.DEPLOYS_ON_LOCATION);
        addIcons(Icon.HOTH);
        addImmuneToCardTitle(Title.Alter);
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.Rebel_Base_system;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        Filter here = Filters.here(self);
        Filter starDestroyerExceptExecutor = Filters.and(Filters.Star_Destroyer, Filters.not(Filters.Executor));
        Filter imperialPilots = Filters.and(Filters.Imperial, Filters.pilot);
        Filter starDestroyerPilotedByUniqueImperial = Filters.and(Filters.Star_Destroyer, Filters.hasPiloting(self, Filters.and(Filters.unique, Filters.Imperial)));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.or(starDestroyerExceptExecutor, imperialPilots), -1, here));
        modifiers.add(new MayNotHavePowerReducedModifier(self, starDestroyerPilotedByUniqueImperial, playerId));
        modifiers.add(new MayNotHavePowerReducedModifier(self, starDestroyerPilotedByUniqueImperial, opponent));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String opponent = game.getOpponent(self.getOwner());
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        if (TriggerConditions.isTableChanged(game, effectResult)) {
            Filter havenHere = Filters.and(Filters.Haven, Filters.here(self));
            if (GameConditions.canTargetToCancel(game, self, havenHere)) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
                action.setSingletonTrigger(true);
                // Build action using common utility
                CancelCardActionBuilder.buildCancelCardAction(action, havenHere, Title.Haven);
                actions.add(action);
            }
            if (GameConditions.controls(game, opponent, Filters.here(self))) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
                action.setSingletonTrigger(true);
                action.setText("Make lost");
                action.appendEffect(
                        new LoseCardFromTableEffect(action, self));
                actions.add(action);
            }
        }
        return actions;
    }
}
