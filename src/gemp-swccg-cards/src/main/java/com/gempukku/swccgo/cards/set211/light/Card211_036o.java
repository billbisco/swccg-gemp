package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.actions.ObjectiveDeployedTriggerAction;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotForceDrainAtLocationModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 11
 * Type: Objective
 * Title: The Galaxy May Need A Legend / We Need Luke Skywalker
 * Text state: o (Printed, 2 August 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: starts with the Ahch-To system (the current card: Ahch-To: Saddle), forbids only non-[Episode
 * VII] Luke (the current card: every non-[Episode VII] character of ability > 4), and the location from Reserve
 * Deck costs 1 Force.
 */
public class Card211_036o extends Card211_036 {
    public Card211_036o() {
        super();
        setGameText("Deploy Ahch-To system and any [Episode VII] battleground. For remainder of game, you may not Force drain on Ahch-To. You may not deploy [Episode I] locations or non-[Episode VII] Luke. Once per game, may take any one card into hand from Force Pile; reshuffle. Luke deploys only to Ahch-To. While this side up, once per turn, may use 1 Force to [download] an Ahch-To location or [Episode VII] battleground. May flip this card if Luke on Ahch-To and a battle was just initiated involving a Resistance character.");
        setTextState(new TextState("211_36", "Printed",
                "PC card image, 2 August 2019 (Virtual Set 11 release); same words on the playtest image of 1 August 2019",
                LocalDate.of(2019, 8, 2), LocalDate.of(2020, 10, 15)));
    }

    @Override
    protected ObjectiveDeployedTriggerAction getGameTextWhenDeployedAction(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        ObjectiveDeployedTriggerAction action = new ObjectiveDeployedTriggerAction(self);
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Ahch_To_system, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Ahch-To system to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.and(Filters.battleground, Icon.EPISODE_VII), true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose [Episode VII] battleground to deploy";
                    }
                });
        return action;
    }

    @Override
    protected RequiredGameTextTriggerAction getGameTextAfterDeploymentCompletedAction(String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new MayNotForceDrainAtLocationModifier(self, Filters.on(Title.Ahch_To), playerId), null));
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new MayNotDeployModifier(self, Filters.or(Filters.and(Filters.location, Icon.EPISODE_I), Filters.and(Filters.Luke, Filters.not(Icon.EPISODE_VII))), playerId), null));
        if (mayNotDeployJediWhileJediOnTable()) {
            action.appendEffect(
                    new AddUntilEndOfGameModifierEffect(action,
                            new MayNotDeployModifier(self, Filters.Jedi, new OnTableCondition(self, Filters.Jedi), playerId), null));
        }
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new MayNotDeployToLocationModifier(self, Filters.Luke, Filters.not(Filters.AhchTo_location)), null));
        return action;
    }

    /** "You may not deploy Jedi while a Jedi on table" was added by PC-E2. */
    protected boolean mayNotDeployJediWhileJediOnTable() {
        return false;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();

        // The card from Force Pile once per game, as on the current card
        GameTextActionId gameTextActionId = GameTextActionId.THE_GALAXY_MAY_NEED_A_LEGEND_FORCE_PILE_UPLOAD;
        List<TopLevelGameTextAction> currentActions = super.getGameTextTopLevelActions(playerId, game, self, gameTextSourceCardId);
        if (currentActions != null) {
            for (TopLevelGameTextAction currentAction : currentActions) {
                if (currentAction.getGameTextActionId() == gameTextActionId)
                    actions.add(currentAction);
            }
        }

        gameTextActionId = GameTextActionId.THE_GALAXY_MAY_NEED_A_LEGEND_DEPLOY_AHCH_TO_LOCATION;
        // Check condition(s)
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.DEPLOY)
                && GameConditions.canUseForce(game, playerId, 1)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy location from Reserve Deck");
            action.setActionMsg("Deploy an Ahch-To location or [Episode VII] battleground from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            // Perform result(s)
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.or(Filters.AhchTo_location, Filters.and(Filters.battleground, Icon.EPISODE_VII)), true));
            actions.add(action);
        }
        return actions;
    }
}
