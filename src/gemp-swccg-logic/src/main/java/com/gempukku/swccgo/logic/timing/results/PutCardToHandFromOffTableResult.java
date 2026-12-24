package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

/**
 * This effect result is triggered when a card is put to hand that was not on the table (e.g. in a card pile, etc.).
 */
public class PutCardToHandFromOffTableResult extends EffectResult {
    private PhysicalCard _card;
    private Action _action;
    private Zone _fromZone;
    private boolean _drawn;

    /**
     * Creates an effect result that is triggered when a card is returned to hand that was not on the table (e.g. in a
     * card pile, etc.).
     * @param action the action performing this effect result
     * @param card the card
     */
    public PutCardToHandFromOffTableResult(Action action, PhysicalCard card) {
        this(action, action.getPerformingPlayer(), card);
        _card = card;
    }

    /**
     * Creates an effect result that is triggered when a card is returned to hand that was not on the table (e.g. in a
     * card pile, etc.).
     * @param action the action performing this effect result
     * @param performingPlayerId the performing player
     * @param card the card
     */
    public PutCardToHandFromOffTableResult(Action action, String performingPlayerId, PhysicalCard card) {
        super(Type.PUT_TO_HAND_FROM_OFF_TABLE, performingPlayerId);
        _card = card;
        _action = action;
    }

    /**
     * Creates an effect result that is triggered when a card is returned to hand that was not on the table (e.g. in a
     * card pile, etc.).
     * @param action the action performing this effect result
     * @param performingPlayerId the performing player
     * @param card the card
     * @param fromZone the zone the card came from (e.g. the card pile)
     * @param drawn true if the card was drawn, false if it was taken into hand
     */
    public PutCardToHandFromOffTableResult(Action action, String performingPlayerId, PhysicalCard card, Zone fromZone, boolean drawn) {
        this(action, performingPlayerId, card);
        _fromZone = fromZone;
        _drawn = drawn;
    }

    /**
     * Gets the zone the card came from (e.g. the card pile).
     * @return the zone, or null if not known
     */
    public Zone getFromZone() {
        return _fromZone;
    }

    /**
     * Determines if the card was drawn (as opposed to taken into hand).
     * @return true or false
     */
    public boolean isDrawn() {
        return _drawn;
    }

    /**
     * Gets the action that put the card into hand (e.g. to check which card's game text took the card into hand).
     * @return the action
     */
    public Action getAction() {
        return _action;
    }

    /**
     * Gets the card returned to hand that was not on the table (e.g. in a card pile, etc.).
     * @return the card
     */
    public PhysicalCard getCard() {
        return _card;
    }

    /**
     * Gets the text to show to describe the effect result.
     * @param game the game
     * @return the text
     */
    @Override
    public String getText(SwccgGame game) {
        return "Took card into hand";
    }
}
