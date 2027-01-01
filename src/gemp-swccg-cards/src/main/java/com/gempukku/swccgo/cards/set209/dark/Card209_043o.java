package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.cards.effects.usage.ForcePerTurnEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DrawCardIntoHandFromForcePileEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 9
 * Type: Effect
 * Title: Shadows Of The Empire
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: any Coruscant site from Reserve Deck for 1 Force once per turn, and the Force Pile draw makes
 * opponent lose 1 Force during either player's turn.
 */
public class Card209_043o extends Card209_043 {
    public Card209_043o() {
        super();
        setGameText("If Agents Of Black Sun on table, deploy on table. Once per turn, may use 1 Force to [download] a Coruscant site. Once per turn, if Emperor on Coruscant, may draw top card of Force Pile (if you occupy three battlegrounds, opponent also loses 1 Force). [Immune to Alter.]");
        setTextState(new TextState("209_43", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018)",
                LocalDate.of(2018, 7, 6), LocalDate.of(2018, 11, 1)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();

        GameTextActionId gameTextActionId = GameTextActionId.SHADOWS_OF_THE_EMPIRE__DOWNLOAD_IMPERIAL_SQUARE;
        // Check condition(s)
        if (mayDeploySiteFromReserveDeck(game, playerId, self, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canUseForce(game, playerId, siteCost())
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy " + siteText() + " from Reserve Deck");
            action.setActionMsg("Deploy " + siteText() + " from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerId, siteCost()));
            // Perform result(s)
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, siteFilter(), true));
            actions.add(action);
        }

        gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        // Check condition(s)
        if ((forceLossDuringYourTurnOnly() ? GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId) : GameConditions.isOncePerTurnForForce(game, self, playerId, gameTextSourceCardId, gameTextActionId))
                && GameConditions.hasForcePile(game, playerId)
                && GameConditions.canSpot(game, self, Filters.and(Filters.Emperor, Filters.on(Title.Coruscant)))) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setOpponentMeant(game.getOpponent(playerId));
            action.setText("Draw top card of Force Pile");
            action.setActionMsg("Draw top card of Force Pile");
            // Update usage limit(s)
            action.appendUsage(
                    new ForcePerTurnEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new DrawCardIntoHandFromForcePileEffect(action, playerId) {
                        @Override
                        protected void cardDrawnIntoHand(PhysicalCard card) {
                            if (card != null
                                    && GameConditions.occupies(game, playerId, 3, Filters.battleground)
                                    && (!forceLossDuringYourTurnOnly() || GameConditions.isDuringYourTurn(game, self))) {
                                action.appendEffect(
                                        new LoseForceEffect(action, game.getOpponent(playerId), 1));
                            }
                        }
                    });
            actions.add(action);
        }
        return actions;
    }

    protected boolean mayDeploySiteFromReserveDeck(SwccgGame game, String playerId, PhysicalCard self, int gameTextSourceCardId, GameTextActionId gameTextActionId) {
        return GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId);
    }

    protected int siteCost() {
        return 1;
    }

    protected Filter siteFilter() {
        return Filters.Coruscant_site;
    }

    protected String siteText() {
        return "a Coruscant site";
    }

    protected boolean forceLossDuringYourTurnOnly() {
        return false;
    }
}
