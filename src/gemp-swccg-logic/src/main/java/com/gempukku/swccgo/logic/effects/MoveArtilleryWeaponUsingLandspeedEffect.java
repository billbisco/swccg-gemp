package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.results.AttachedCardFromTableResult;

import java.util.Collection;

/**
 * An effect in which one or more characters 'carry' an artillery weapon to another site using their landspeed. The
 * characters and the artillery weapon all move simultaneously, so if any of the characters may not move then none do.
 */
public class MoveArtilleryWeaponUsingLandspeedEffect extends MoveUsingLandspeedEffect {
    private PhysicalCard _artilleryWeapon;

    /**
     * Creates an effect in which one or more characters 'carry' an artillery weapon using landspeed.
     * @param action the action performing this effect
     * @param artilleryWeapon the artillery weapon
     * @param carriers the characters that carry the artillery weapon
     * @param moveFrom the site to move from
     * @param moveTo the site to move to
     */
    public MoveArtilleryWeaponUsingLandspeedEffect(Action action, PhysicalCard artilleryWeapon, Collection<PhysicalCard> carriers, PhysicalCard moveFrom, PhysicalCard moveTo) {
        super(action, carriers, moveFrom, moveTo, false, false);
        _artilleryWeapon = artilleryWeapon;
    }

    @Override
    protected void movedToNextSite(SwccgGame game, PhysicalCard fromSite, PhysicalCard toSite) {
        // The artillery weapon may have left the table (or the site) in response to the move
        GameState gameState = game.getGameState();
        if (!Filters.onTable.accepts(game, _artilleryWeapon)
                || !Filters.sameCardId(fromSite).accepts(game, game.getModifiersQuerying().getLocationThatCardIsAt(gameState, _artilleryWeapon)))
            return;

        String playerId = _action.getPerformingPlayer();
        gameState.sendMessage(playerId + " carries " + GameUtils.getCardLink(_artilleryWeapon) + " to " + GameUtils.getCardLink(toSite));
        gameState.moveCardToAttached(_artilleryWeapon, toSite);
        game.getActionsEnvironment().emitEffectResult(new AttachedCardFromTableResult(playerId, _artilleryWeapon, toSite));
    }
}
