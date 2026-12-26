package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.AbstractUsedOrStartingInterrupt;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.PutCardFromVoidInLostPileEffect;
import com.gempukku.swccgo.logic.effects.PutCardFromVoidInReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardsFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Combat Readiness (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Also a Used Interrupt. No icon limit on the locations; two Effects plus one for each additional battleground of yours. Needs a battleground system.
 * Superseded by the Players Committee sheet of Virtual Set 8 (text of 25 June 2007).
 */
public class Card1108_030o extends AbstractUsedOrStartingInterrupt {
    public Card1108_030o() {
        super(Side.DARK, 5, Title.Combat_Readiness, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_8, Rarity.V);
        setVirtualSuffix(true);
        setLore("Imperial troops remain prepared for quick deployment to seize valuable terrain.");
        setGameText("USED: Place on top of your Reserve Deck. STARTING: If your starting location was a battleground system, deploy up to two related locations (one must be a site) and up to two Effects (plus one Effect for each additional battleground you have on table) that are always [Immune to Alter]. Place Interrupt in Lost Pile.");
        addIcons(Icon.ENDOR);
        setTextState(new TextState("1108_30", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2007, 6, 25)));
    }



    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.USED);
        action.setText("Place on top of Reserve Deck");
        // Allow response(s)
        action.allowResponses("Place " + GameUtils.getCardLink(self) + " on top of Reserve Deck",
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        action.appendEffect(
                                new PutCardFromVoidInReserveDeckEffect(action, playerId, self));
                    }
                });
        return Collections.singletonList(action);
    }

    @Override
    protected PlayInterruptAction getGameTextStartingAction(final String playerId, final SwccgGame game, final PhysicalCard self) {
        final PhysicalCard startingLocation = game.getModifiersQuerying().getStartingLocation(playerId);
        // Check condition(s)
        if (startingLocation == null || !Filters.system.accepts(game, startingLocation) || !startingLocation.isStartingLocationBattleground())
            return null;

        final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.STARTING);
        action.setText("Deploy locations and Effects from Reserve Deck");
        // Allow response(s)
        action.allowResponses("Deploy up to two related locations and Effects from Reserve Deck",
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        final Filter related = Filters.and(Filters.location, Filters.relatedLocationEvenWhenNotInPlay(startingLocation));
                        final int before = Filters.countTopLocationsOnTable(game, Filters.and(Filters.site, related));
                        action.appendEffect(
                                new DeployCardsFromReserveDeckEffect(action, Filters.and(Filters.site, related), 0, 1, true, false));
                        action.appendEffect(
                                new PassthruEffect(action) {
                                    @Override
                                    protected void doPlayEffect(SwccgGame game) {
                                        // one of the two must be a site
                                        if (Filters.countTopLocationsOnTable(game, Filters.and(Filters.site, related)) > before)
                                            action.insertEffect(
                                                    new DeployCardsFromReserveDeckEffect(action, related, 0, 1, true, false));
                                    }
                                });
                        action.appendEffect(
                                new PassthruEffect(action) {
                                    @Override
                                    protected void doPlayEffect(SwccgGame game) {
                                        int additionalBattlegrounds = Math.max(0, Filters.countTopLocationsOnTable(game, Filters.and(Filters.your(playerId), Filters.battleground)) - 1);
                                        action.insertEffect(
                                                new DeployCardsFromReserveDeckEffect(action, Filters.and(Filters.Effect, Filters.always_immune_to_Alter), 0, 2 + additionalBattlegrounds, true, false));
                                    }
                                });
                        action.appendEffect(
                                new PutCardFromVoidInLostPileEffect(action, playerId, self));
                    }
                });
        return action;
    }
}
