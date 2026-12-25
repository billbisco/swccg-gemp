package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.PeekAtTopCardsOfReserveDeckAndChooseCardsToTakeIntoHandEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Computer Interface (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * No limit of two per turn.
 */
public class Card1106_007o extends Card1106_007 {
    public Card1106_007o() {
        super();
        setGameText("If your Lobot on Cloud City, or your aliens occupy 3 Cloud City sites, look at the top 3 cards of your Reserve Deck. Take any or all of them into hand, and replace the others in any order.");
        setTextState(new TextState("1106_7", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__COMPUTER_INTERFACE_V__PEEK;
        if ( GameConditions.hasReserveDeck(game, playerId)
                && (GameConditions.canSpot(game, self, Filters.and(Filters.your(self), Filters.Lobot, Filters.on_Cloud_City))
                || GameConditions.occupiesWith(game, self, playerId, 3, Filters.Cloud_City_site, Filters.alien))) {
            final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId);
            action.setText("Peek at top 3 cards of Reserve Deck");
            
            action.allowResponses("Peek at the top three cards of Reserve Deck",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(
                                    new PeekAtTopCardsOfReserveDeckAndChooseCardsToTakeIntoHandEffect(action, playerId, 3, 0, 3));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }
}
