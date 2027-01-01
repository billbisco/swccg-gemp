package com.gempukku.swccgo.cards.set54.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.set4.dark.Card4_143;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Revised Dagobah
 * Title: HoloNet Transmission
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint takes the card from Reserve Deck. The printed card (Card4_143o) and the current card
 * (Card4_143) take it from Used Pile. It may be a misprint, but it is what the card says.
 */
public class Card54_143 extends Card4_143 {
    public Card54_143() {
        super();
        setGameText("USED: Cancel Transmission Terminated. LOST: Take one Imperial or Visage Of The Emperor into hand from Reserve Deck; reshuffle.");
        setTextState(new TextState("4_143", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected void addTakeIntoHandAction(List<PlayInterruptAction> actions, final String playerId, SwccgGame game, final PhysicalCard self) {
        GameTextActionId gameTextActionId = GameTextActionId.HOLONET_TRANSMISSION__UPLOAD_IMPERIAL_OR_VISAGE_OF_THE_EMPEROR;

        // Check condition(s)
        if (GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId, CardSubtype.LOST);
            action.setText("Take card into hand from Reserve Deck");
            // Allow response(s)
            action.allowResponses("Take an Imperial or Visage Of The Emperor into hand from Reserve Deck",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.or(Filters.Imperial, Filters.Visage_Of_The_Emperor), true));
                        }
                    }
            );
            actions.add(action);
        }
    }
}
