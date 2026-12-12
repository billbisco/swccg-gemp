package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.EffectResult;

/**
 * This effect result is emitted when a destiny draw for Trample is successful.
 */
public class TrampleDestinySuccessfulResult extends EffectResult {
    private final PhysicalCard _target;

    /**
     * Creates an effect that is emitted when a destiny draw for Trample is successful.
     * @param playerId the player whose destiny draw was successful
     */
    public TrampleDestinySuccessfulResult(String playerId) {
        this(playerId, null);
    }

    /**
     * @param target the card Trample succeeded against, when the card that emitted this still has it
     */
    public TrampleDestinySuccessfulResult(String playerId, PhysicalCard target) {
        super(Type.TRAMPLE_DESTINY_SUCCESSFUL, playerId);
        _target = target;
    }

    /** The card Trample succeeded against, or null when the older constructor was used. */
    public PhysicalCard getTarget() {
        return _target;
    }

    /**
     * Gets the text to show to describe the effect result.
     * @param game the game
     * @return the text
     */
    @Override
    public String getText(SwccgGame game) {
        return "Trample destiny draw successful";
    }
}
