package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Ur'Ru'r (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Once each turn he relocates to an adjacent site for free or activates 1 Force.
 */
public class Card1108_048o extends Card1108_048 {
    public Card1108_048o() {
        super();
        setGameText("Deploys only on Tatooine. Once per turn while with URoRRuR'R'R, you may [download] one weapon with \"Tusken\" in the lore here. Your weapon destiny draws with such weapons are each +2. During your turn, you may relocate UR'Ru'R to an adjacent site for free (as a regular move) or activate 1 Force.");
        setTextState(new TextState("1108_48", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        boolean mayChoose = GameConditions.isDuringYourTurn(game, playerId)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_3);
        GameTextActionId id1 = GameTextActionId.EARLIER_VERSION__SEARCH_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && GameConditions.isWith(game, self, Filters.URoRRuRRR) && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, id1)) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Deploy weapon with Tusken in lore here from Reserve Deck");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendEffect(
                    new DeployCardToLocationFromReserveDeckEffect(action1, Filters.and(Filters.weapon, Filters.loreContains("Tusken")), Filters.here(self), false, true));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id2)
                && mayChoose && Filters.hasNotPerformedRegularMove.accepts(game, self) && GameConditions.canTarget(game, self, Filters.and(Filters.adjacentSite(self), Filters.locationCanBeRelocatedTo(self, 0)))) {
            final TopLevelGameTextAction action2 = new TopLevelGameTextAction(self, gameTextSourceCardId, id2);
            action2.setText("Relocate to adjacent site");
            action2.appendUsage(
                    new OncePerTurnEffect(action2));
            action2.appendTargeting(
                    new TargetCardOnTableEffect(action2, playerId, "Choose adjacent site", Filters.and(Filters.adjacentSite(self), Filters.locationCanBeRelocatedTo(self, 0))) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                            action2.addAnimationGroup(targetedCard);
                            action2.allowResponses("Relocate Ur'Ru'r to " + GameUtils.getCardLink(targetedCard),
                                    new RespondableEffect(action2) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            final PhysicalCard finalTarget = action2.getPrimaryTargetCard(targetGroupId);
                                            action2.appendEffect(
                                                    new RelocateBetweenLocationsEffect(action2, self, finalTarget, true));
                                        }
                                    });
                        }
                    });
            actions.add(action2);
        }
        GameTextActionId id3 = GameTextActionId.OTHER_CARD_ACTION_3;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id3)
                && mayChoose && GameConditions.canActivateForce(game, playerId)) {
            final TopLevelGameTextAction action3 = new TopLevelGameTextAction(self, gameTextSourceCardId, id3);
            action3.setText("Activate 1 Force");
            action3.appendUsage(
                    new OncePerTurnEffect(action3));
            action3.appendEffect(
                    new ActivateForceEffect(action3, playerId, 1));
            actions.add(action3);
        }
        return actions;
    }
}
