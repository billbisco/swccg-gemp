package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Icon;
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

import java.time.LocalDate;

/**
 * Set 12: Slip Sliding Away (V)
 * Text state: o2 (PC-E2) (docs/legacy-versions.md "Text states")
 * Superseded by the Players Committee errata sheet (22 December 2023).
 */
public class Card212_004o2 extends Card212_004 {
    public Card212_004o2() {
        super();
        setGameText("If you have deployed a site (except Imperial Square) with exactly two [Dark Side] (and no other locations), deploy a related (or mobile) battleground site and up to three Effects that deploy for free and are always immune to Alter. Place Interrupt in Lost Pile.");
        setTextState(new TextState("212_4", "PC-E2",
                "Players Committee errata sheet \"April 2022\" and \"Current Rulings and Errata\", 21 April 2022; the card image is of 20 April 2022 (marked E1)",
                LocalDate.of(2022, 4, 21), LocalDate.of(2023, 12, 22)));
    }

    @Override
    protected PlayInterruptAction getGameTextStartingAction(final String playerId, final SwccgGame game, final PhysicalCard self) {
        PhysicalCard startingSite = Card212_004o.startingSite(game, playerId, self);
        if (startingSite == null || Filters.Coruscant_Imperial_Square.accepts(game, startingSite)) {
            return null;
        }
        final Filter related = startingSite.getPartOfSystem() != null ? Filters.partOfSystem(startingSite.getPartOfSystem()) : Filters.none;
        final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.STARTING);
        action.setText("Deploy a related (or mobile) battleground site and Effects from Reserve Deck");
        action.allowResponses(
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        action.appendEffect(
                                new DeployCardFromReserveDeckEffect(action, Filters.and(Filters.battleground_site, Filters.or(related, Icon.MOBILE)), true, false));
                        action.appendEffect(
                                new DeployCardsFromReserveDeckEffect(action, Filters.and(Filters.Effect, Filters.deploysForFree, Filters.always_immune_to_Alter), 1, 3, true, false));
                        action.appendEffect(
                                new PutCardFromVoidInLostPileEffect(action, playerId, self));
                    }
                });
        return action;
    }
}
