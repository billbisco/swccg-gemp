package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 4
 * Text state: 204_41o (docs/legacy-versions.md "Text states")
 * <p>
 * General Hux as first published: his once per game upload may also take Strategic Reserves.
 */
public class Card204_041o extends Card204_041 {
    public Card204_041o() {
        setGameText("[Pilot] 3. Deploys -2 aboard Finalizer. Your First Order characters and [First Order] starships are destiny +1. Once per game, may [upload] Strategic Reserves or a First Order stormtrooper.");
        setTextState(new TextState("204_41", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 4 released 29 June 2016",
                LocalDate.of(2016, 6, 29), LocalDate.of(2019, 5, 31)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.GENERAL_HUX__UPLOAD_FIRST_ORDER_STORMTROOPER;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Take card into hand from Reserve Deck");
            action.setActionMsg("Take Strategic Reserves or a First Order stormtrooper into hand from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.or(Filters.Strategic_Reserves, Filters.and(Filters.First_Order_character, Filters.stormtrooper)), true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
