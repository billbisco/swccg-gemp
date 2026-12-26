package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.choose.ExchangeCardInHandWithCardInLostPileEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 0
 * Type: Interrupt
 * Subtype: Used Or Lost
 * Title: Sith Fury (V)
 * Text state: o1 (PC-E1, 22 March 2020; PC card image of 12 May 2020; the image of 31 July 2022 prints the same words; docs/legacy-versions.md "Text states")
 * <p>
 * USED as Card200_123o; LOST exchanges a Dark Jedi in hand with a Dark Jedi in Lost Pile, for no Force.
 */
public class Card200_123o1 extends Card200_123o {
    public Card200_123o1() {
        super();
        setGameText("USED: If you just drew a character for destiny, take that card into hand to cancel and redraw that destiny. LOST: Once per game, exchange a Dark Jedi in hand with a Dark Jedi in Lost Pile.");
        setTextState(new TextState("200_123", "PC-E1",
                "Players Committee \"Current Rulings and Errata\", 22 March 2020 (Tweak Set); the card image is of 12 May 2020; same words on the image of 31 July 2022",
                LocalDate.of(2020, 3, 22), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        GameTextActionId gameTextActionId = GameTextActionId.SITH_FURY__EXCHANGE_CARD;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.hasInHand(game, playerId, Filters.Dark_Jedi)
                && GameConditions.canSearchLostPile(game, playerId, self, gameTextActionId)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId, CardSubtype.LOST);
            action.setText("Exchange Dark Jedi with Lost Pile");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Allow response(s)
            action.allowResponses("Exchange a Dark Jedi in hand with a Dark Jedi in Lost Pile",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new ExchangeCardInHandWithCardInLostPileEffect(action, playerId, Filters.Dark_Jedi, Filters.Dark_Jedi));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }
}
