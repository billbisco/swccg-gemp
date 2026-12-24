package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.seats.BattleStart;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.Collection;

/**
 * This effect records the battle being initiated at a location.
 */
class RecordBattleInitiatedEffect extends AbstractSuccessfulEffect {
    private String _performingPlayerId;
    private PhysicalCard _location;
    private boolean _isLocalTrouble;
    private Collection<PhysicalCard> _localTroubleParticipants;
    private boolean _isBesieged;
    private Collection<PhysicalCard> _besiegedParticipants;
    private Collection<Modifier> _extraModifiers;
    private BattleSides _sides;

    /**
     * Creates an effect that records the battle being initiated at a location for the purposes of the game keeping
     * track of which cards were involved in the battle.
     * @param action the action performing this effect
     * @param location the battle location
     * @param isLocalTrouble true if battle is a Local Trouble battle, otherwise false
     * @param localTroubleParticipants the Local Trouble battle participants, or null if not a Local Trouble battle
     * @param sides who fights whom in a game with more than two players, otherwise null
     */
    public RecordBattleInitiatedEffect(Action action, PhysicalCard location, boolean isLocalTrouble, Collection<PhysicalCard> localTroubleParticipants, boolean isBesieged, Collection<PhysicalCard> besiegedParticipants, Collection<Modifier> extraModifiers, BattleSides sides) {
        super(action);
        _performingPlayerId = action.getPerformingPlayer();
        _location = location;
        _isLocalTrouble = isLocalTrouble;
        _localTroubleParticipants = localTroubleParticipants;
        _isBesieged = isBesieged;
        _besiegedParticipants = besiegedParticipants;
        _extraModifiers = extraModifiers;
        _sides = sides;
    }

    @Override
    public void doPlayEffect(SwccgGame game) {
        GameState gameState = game.getGameState();

        // Begin battle
        String battleType = _isBesieged ? "Besieged " : (_isLocalTrouble ? "Local Trouble " : "");
        String msgText = _performingPlayerId + " initiates " + battleType + "battle at " + GameUtils.getCardLink(_location);
        if (_sides != null) {
            msgText += " against " + BattleStart.names(_sides.getDefenders());
            // In a free-for-all whoever was in the battle first chooses before those who joined; in teams people come before bots
            _sides.drawOrder(gameState.getRandom(), !gameState.getSeatsInPlay().getPlan().getMode().isTeams());
        }
        gameState.sendMessage(msgText);
        gameState.beginBattle(_performingPlayerId, _location, _isLocalTrouble, _localTroubleParticipants, _isBesieged, _besiegedParticipants, _extraModifiers, _sides);
    }
}
