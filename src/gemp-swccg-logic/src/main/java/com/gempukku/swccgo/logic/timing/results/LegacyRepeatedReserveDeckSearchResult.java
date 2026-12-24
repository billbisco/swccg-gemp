package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.EffectResult;

/**
 * The effect result that is emitted when a player finished an attempt to take a card into hand or deploy a card from own
 * Reserve Deck (found or not), except the first attempt of the turn. Only emitted while a card on table responds to it.
 */
public class LegacyRepeatedReserveDeckSearchResult extends EffectResult {

    /**
     * Creates an effect result for an attempt after the first in the turn.
     * @param playerId the player who searched
     */
    public LegacyRepeatedReserveDeckSearchResult(String playerId) {
        super(Type.LEGACY__REPEATED_RESERVE_DECK_SEARCH, playerId);
    }

    @Override
    public String getText(SwccgGame game) {
        return "Just searched Reserve Deck again this turn";
    }
}
