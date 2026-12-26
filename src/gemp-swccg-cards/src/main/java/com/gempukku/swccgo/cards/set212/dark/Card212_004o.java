package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.PutCardFromVoidInLostPileEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardsFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 12: Slip Sliding Away (V)
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card212_004o extends Card212_004 {
    public Card212_004o() {
        super();
        setGameText("If you have deployed a site with exactly two [Dark Side] (and no other locations), deploy a battleground site. Then, unless you have deployed a site with \"Palace\" in title, may deploy up to three Effects that are always immune to Alter. Place Interrupt in Lost Pile.");
        setTextState(new TextState("212_4", "Printed",
                "PC card image, 12 May 2020",
                LocalDate.of(2020, 5, 12), LocalDate.of(2020, 10, 15)));
    }

    /** The one location you have deployed, if it is a site with exactly two [Dark Side] icons, else null. */
    static PhysicalCard startingSite(SwccgGame game, String playerId, PhysicalCard self) {
        List<PhysicalCard> locations = locationsDeployed(game, playerId);
        Filter siteWithTwoDarkSideIcons = Filters.and(Filters.owner(playerId), Filters.site, Filters.forceIconCount(self, Icon.DARK_FORCE, 2));
        return locations.size() == 1 && siteWithTwoDarkSideIcons.accepts(game, locations.get(0)) ? locations.get(0) : null;
    }

    static List<PhysicalCard> locationsDeployed(SwccgGame game, String playerId) {
        List<PhysicalCard> locations = new LinkedList<>();
        for (PhysicalCard card : game.getModifiersQuerying().getCardsPlayedThisGame(playerId)) {
            if (Filters.location.accepts(game, card)) {
                locations.add(card);
            }
        }
        return locations;
    }

    /** A site that means no Effects are deployed. */
    protected Filter noEffectsSite() {
        return Filters.and(Filters.site, Filters.titleContains("Palace"));
    }

    protected int minimumEffects() {
        return 0;
    }

    @Override
    protected PlayInterruptAction getGameTextStartingAction(final String playerId, final SwccgGame game, final PhysicalCard self) {
        if (startingSite(game, playerId, self) == null) {
            return null;
        }
        final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.STARTING);
        action.setText("Deploy a battleground site and Effects from Reserve Deck");
        action.allowResponses(
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        action.appendEffect(
                                new DeployCardFromReserveDeckEffect(action, Filters.battleground_site, true, false));
                        action.appendEffect(
                                new PassthruEffect(action) {
                                    @Override
                                    protected void doPlayEffect(SwccgGame game) {
                                        // Counts the battleground site just deployed as well
                                        if (!Filters.canSpot(locationsDeployed(game, playerId), game, noEffectsSite())) {
                                            action.appendEffect(
                                                    new DeployCardsFromReserveDeckEffect(action, Filters.and(Filters.Effect, Filters.always_immune_to_Alter), minimumEffects(), 3, true, false));
                                        }
                                        action.appendEffect(
                                                new PutCardFromVoidInLostPileEffect(action, playerId, self));
                                    }
                                });
                    }
                });
        return action;
    }
}
