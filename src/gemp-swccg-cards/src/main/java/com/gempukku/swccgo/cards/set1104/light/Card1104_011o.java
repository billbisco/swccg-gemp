package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.actions.ObjectiveDeployedTriggerAction;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Local Uprising (V)
 * Text state: o (Original Virtual Set 4 slip (4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Echo Command Center starts too, T-47 Battle Formation may be played twice (and is not placed out of play).
 */
public class Card1104_011o extends Card1104_011 {
    public Card1104_011o() {
        super();
        setGameText("Deploy Hoth, Echo Command Center, and Main Power Generators. May deploy Echo Base Garrison and/or Maneuvering Flaps. For remainder of game, you may not play Hoth Sentry or non-Hoth locations (except Rendezvous Point), and you may only play T-47 Battle Formation twice. While this side up, once per turn, you may [download] one exterior Hoth site or non-unique Rebel to Hoth. Flip this card during your move phase if your T-47s and/or non-unique Rebels control 3 exterior Hoth sites. Place out of play if 1st Marker \"blown away.\"");
        setTextState(new TextState("1104_11", "Printed",
                "Original Virtual Set 4 slip (4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2003, 6, 10)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();

        GameTextActionId deployActionId = GameTextActionId.LEGACY__LOCAL_UPRISING__DEPLOY_SITE_OR_REBEL;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, deployActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, deployActionId)) {

            final TopLevelGameTextAction siteAction = new TopLevelGameTextAction(self, gameTextSourceCardId, deployActionId);
            siteAction.setText("Deploy an exterior Hoth site from Reserve Deck");
            siteAction.setActionMsg("Deploy an exterior Hoth site from Reserve Deck");
            siteAction.appendUsage(
                    new OncePerTurnEffect(siteAction));
            siteAction.appendEffect(
                    new DeployCardFromReserveDeckEffect(siteAction, Filters.exterior_Hoth_site, true));
            actions.add(siteAction);

            final TopLevelGameTextAction rebelAction = new TopLevelGameTextAction(self, gameTextSourceCardId, deployActionId);
            rebelAction.setText("Deploy a non-unique Rebel to Hoth from Reserve Deck");
            rebelAction.setActionMsg("Deploy a non-unique Rebel to Hoth from Reserve Deck");
            rebelAction.appendUsage(
                    new OncePerTurnEffect(rebelAction));
            rebelAction.appendEffect(
                    new DeployCardToLocationFromReserveDeckEffect(rebelAction, Filters.and(Filters.non_unique, Filters.Rebel), Filters.Hoth_location, true));
            actions.add(rebelAction);
        }

        GameTextActionId flipActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, flipActionId, Phase.MOVE)
                && GameConditions.canBeFlipped(game, self)
                && GameConditions.controlsWith(game, self, playerId, 3, Filters.exterior_Hoth_site, Filters.or(Filters.T_47, Filters.and(Filters.non_unique, Filters.Rebel)))) {
            final TopLevelGameTextAction flipAction = new TopLevelGameTextAction(self, gameTextSourceCardId, flipActionId);
            flipAction.setText("Flip");
            flipAction.appendUsage(
                    new OncePerPhaseEffect(flipAction));
            flipAction.appendEffect(
                    new FlipCardEffect(flipAction, self));
            actions.add(flipAction);
        }

        return actions;
    }

    @Override
    protected ObjectiveDeployedTriggerAction getGameTextWhenDeployedAction(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        ObjectiveDeployedTriggerAction action = new ObjectiveDeployedTriggerAction(self);
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Hoth_system, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Hoth system to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Echo_Command_Center, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Echo Command Center to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Main_Power_Generators, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Main Power Generators to deploy";
                    }
                });
        action.appendOptionalEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.title("Echo Base Garrison"), true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Echo Base Garrison to deploy";
                    }
                });
        action.appendOptionalEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Maneuvering_Flaps, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Maneuvering Flaps to deploy";
                    }
                });
        return action;
    }

    /** "may only play ... twice" */
    static Condition playedTwice(final PhysicalCard self, final Filter filter) {
        return new Condition() {
            @Override
            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                return Filters.filterCount(modifiersQuerying.getCardsPlayedThisGame(self.getOwner()), gameState.getGame(), 2, filter).size() >= 2;
            }
        };
    }

    static List<Modifier> restrictions(PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotPlayModifier(self, Filters.or(Filters.Hoth_Sentry, Filters.and(Filters.location, Filters.not(Filters.Hoth_location), Filters.not(Filters.title(Title.Rendezvous_Point)))), self.getOwner()));
        modifiers.add(new MayNotPlayModifier(self, Filters.title(Title.T_47_Battle_Formation), playedTwice(self, Filters.title(Title.T_47_Battle_Formation)), self.getOwner()));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return restrictions(self);
    }
}
