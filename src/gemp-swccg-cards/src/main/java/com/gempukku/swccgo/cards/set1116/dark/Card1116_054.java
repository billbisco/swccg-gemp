package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.cards.AbstractSite;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.filters.LegacyCreatureFilters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotMoveFromLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.EatenResult;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Location
 * Subtype: Site
 * Title: Execution Arena (Pit)
 */
public class Card1116_054 extends AbstractSite {
    private static final GameTextActionId FORCE_LOSS = GameTextActionId.OTHER_CARD_ACTION_1;

    public Card1116_054() {
        super(Side.DARK, "Execution Arena (Pit)", Uniqueness.DIAMOND_1, ExpansionSet.VIRTUAL_ORIGINAL_SET_16, Rarity.V);
        setLocationLightSideGameText("May not deploy to Bespin, Dagobah, Endor or Hoth. While a creature here, your characters present may not move from here. If a creature here is lost, its owner loses 3 Force.");
        setLocationDarkSideGameText("If opponent's character here was just eaten, retrieve 3 Force (6 if Padme). If you control an adjacent site during your control phase (and a ferocious creature here), opponent loses 1 Force.");
        addIcon(Icon.LIGHT_FORCE, 1);
        addIcon(Icon.DARK_FORCE, 1);
        addIcons(Icon.TATOOINE, Icon.EPISODE_I, Icon.EXTERIOR_SITE, Icon.PLANET);
        addMayNotBePartOfSystem(Title.Bespin);
        addMayNotBePartOfSystem(Title.Dagobah);
        addMayNotBePartOfSystem(Title.Endor);
        addMayNotBePartOfSystem(Title.Hoth);
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotMoveFromLocationModifier(self, Filters.and(Filters.owner(playerOnLightSideOfLocation), Filters.character, Filters.present(self)),
                new AtCondition(self, Filters.creature, self), self));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextLightSideRequiredAfterTriggers(String playerOnLightSideOfLocation, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.justLostFromLocation(game, effectResult, Filters.creature, self)) {
            PhysicalCard creature = ((LostFromTableResult) effectResult).getCard();

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Make " + creature.getOwner() + " lose 3 Force");
            action.setActionMsg("Make " + creature.getOwner() + " lose 3 Force because " + GameUtils.getCardLink(creature) + " was lost");
            // Perform result(s)
            action.appendEffect(
                    new LoseForceEffect(action, creature.getOwner(), 3));
            return Collections.singletonList(action);
        }
        return null;
    }

    private static boolean mayMakeOpponentLoseForce(SwccgGame game, PhysicalCard self, String playerOnDarkSideOfLocation, int gameTextSourceCardId) {
        return GameConditions.isOnceDuringYourPhase(game, self, playerOnDarkSideOfLocation, gameTextSourceCardId, FORCE_LOSS, Phase.CONTROL)
                && GameConditions.canSpot(game, self, Filters.and(LegacyCreatureFilters.ferocious, Filters.at(self)))
                && GameConditions.controls(game, playerOnDarkSideOfLocation, Filters.adjacentSite(self));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextDarkSideTopLevelActions(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (mayMakeOpponentLoseForce(game, self, playerOnDarkSideOfLocation, gameTextSourceCardId)) {

            TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerOnDarkSideOfLocation, gameTextSourceCardId, FORCE_LOSS);
            action.setOpponentMeant(game.getOpponent(playerOnDarkSideOfLocation));
            action.setText("Make opponent lose 1 Force");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new LoseForceEffect(action, game.getOpponent(playerOnDarkSideOfLocation), 1));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextDarkSideRequiredAfterTriggers(String playerOnDarkSideOfLocation, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String opponent = game.getOpponent(playerOnDarkSideOfLocation);

        // Check condition(s)
        if (TriggerConditions.justEatenAt(game, effectResult, Filters.and(Filters.owner(opponent), Filters.character), self)) {
            int amount = Filters.persona(Persona.AMIDALA).accepts(game, ((EatenResult) effectResult).getCardEaten()) ? 6 : 3;

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setPerformingPlayer(playerOnDarkSideOfLocation);
            action.setText("Retrieve " + amount + " Force");
            // Perform result(s)
            action.appendEffect(
                    new RetrieveForceEffect(action, playerOnDarkSideOfLocation, amount));
            actions.add(action);
        }

        // The Force loss is mandatory, so it happens at end of the phase if it was not initiated during the phase
        if (TriggerConditions.isEndOfYourPhase(game, effectResult, Phase.CONTROL, playerOnDarkSideOfLocation)
                && mayMakeOpponentLoseForce(game, self, playerOnDarkSideOfLocation, gameTextSourceCardId)) {

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, FORCE_LOSS);
            action.setPerformingPlayer(playerOnDarkSideOfLocation);
            action.setText("Make opponent lose 1 Force");
            // Perform result(s)
            action.appendEffect(
                    new LoseForceEffect(action, opponent, 1));
            actions.add(action);
        }
        return actions;
    }
}
