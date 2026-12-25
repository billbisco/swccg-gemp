package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.cards.AbstractLostOrStartingInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TakeCardFromVoidIntoHandEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 8
 * Text state: 208_46o (docs/legacy-versions.md "Text states")
 * <p>
 * You Know What I've Come For as first published: a Lost Or Starting Interrupt that deploys a [First Order] shuttle (deploy -2)
 * from hand or Reserve Deck.
 */
public class Card208_046o extends AbstractLostOrStartingInterrupt {
    public Card208_046o() {
        super(Side.DARK, 4, "You Know What I've Come For", Uniqueness.UNIQUE, ExpansionSet.SET_8, Rarity.V);
        setGameText("LOST: Deploy a [First Order] shuttle (deploy -2) from hand (or Reserve Deck; reshuffle). STARTING: Deploy Jakku: Landing Site, Bow To The First Order, and one Effect that deploys on table and is always immune to Alter. Place this Interrupt in hand.");
        addIcons(Icon.EPISODE_VII, Icon.VIRTUAL_SET_8);
        setTextState(new TextState("208_46", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 8 released 30 November 2017",
                LocalDate.of(2017, 11, 30), LocalDate.of(2018, 7, 9)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<>();
        final Filter shuttle = Filters.and(Filters.shuttle, Icon.FIRST_ORDER);

        // Check condition(s)
        if (!GameConditions.isDuringYourPhase(game, self, Phase.DEPLOY))
            return actions;

        if (GameConditions.hasInHand(game, playerId, Filters.and(shuttle, Filters.deployable(self, null, false, -2)))) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.LOST);
            action.setText("Deploy shuttle from hand");
            // Allow response(s)
            action.allowResponses("Deploy a [First Order] shuttle from hand",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new DeployCardFromHandEffect(action, playerId, shuttle, -2));
                        }
                    }
            );
            actions.add(action);
        }

        GameTextActionId gameTextActionId = GameTextActionId.YOU_KNOW_WHAT_IVE_COME_FOR__UPLOAD_FIRST_ORDER_SHUTTLE;

        // Check condition(s)
        if (GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId, CardSubtype.LOST);
            action.setText("Deploy shuttle from Reserve Deck");
            // Allow response(s)
            action.allowResponses("Deploy a [First Order] shuttle from Reserve Deck",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new DeployCardFromReserveDeckEffect(action, shuttle, -2, true));
                        }
                    }
            );
            actions.add(action);
        }
        return actions;
    }

    @Override
    protected PlayInterruptAction getGameTextStartingAction(final String playerId, final SwccgGame game, final PhysicalCard self) {
        // Check condition(s)
        final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.STARTING);
        action.setText("Deploy cards from Reserve Deck");
        // Allow response(s)
        action.allowResponses("Deploy Jakku: Landing Site, Bow To The First Order, and one Effect from Reserve Deck",
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        // Perform result(s)
                        if (GameConditions.hasInReserveDeck(game, playerId, Filters.and(Filters.Jakku_Landing_Site, Filters.deployable(self, null, true, 0)))
                                && GameConditions.hasInReserveDeck(game, playerId, Filters.and(Filters.Bow_To_The_First_Order, Filters.deployable(self, null, true, 0)))
                                && GameConditions.hasInReserveDeck(game, playerId, Filters.and(Filters.and(Filters.Effect, Filters.not(Filters.Bow_To_The_First_Order),
                                Filters.always_immune_to_Alter, Filters.or(Filters.gameTextContains("deploy on table"), Filters.gameTextContains("deploy on your side of table")))))) {
                            action.appendEffect(
                                    new DeployCardFromReserveDeckEffect(action, Filters.Jakku_Landing_Site, true, false));
                            action.appendEffect(
                                    new DeployCardFromReserveDeckEffect(action, Filters.Bow_To_The_First_Order, true, false));
                            action.appendEffect(
                                    new DeployCardFromReserveDeckEffect(action, Filters.and(Filters.and(Filters.Effect, Filters.always_immune_to_Alter,
                                            Filters.or(Filters.gameTextContains("deploy on table"), Filters.gameTextContains("deploy on your side of table")))), true, false));
                        }
                        else {
                            action.appendEffect(
                                    new DeployCardFromReserveDeckEffect(action, Filters.none, true, false));
                        }
                        action.appendEffect(
                                new TakeCardFromVoidIntoHandEffect(action, playerId, self));
                    }
                }
        );
        return action;
    }
}
