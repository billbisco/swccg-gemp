package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.communication.UserFeedback;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.asking.AskingSettings;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultUserFeedback implements UserFeedback {
    private SwccgGame _game;
    private Map<String, AwaitingDecision> _awaitingDecisionMap = new HashMap<String, AwaitingDecision>();
    private Map<String, String> _warnings = new HashMap<String, String>();
    private Set<String> _playersWhoDecided = new HashSet<String>();

    private transient boolean _passWithoutChoice;
    private transient volatile Map<String, AskingSettings> _asking;

    public void setGame(SwccgGame game) {
        _game = game;
    }

    /** When this player is asked. Whoever has never set anything is asked every time. */
    public AskingSettings getAsking(String playerId) {
        Map<String, AskingSettings> asking = _asking;
        if (asking == null) {
            synchronized (this) {
                asking = _asking;
                if (asking == null)
                    _asking = asking = new ConcurrentHashMap<>();
            }
        }
        return asking.computeIfAbsent(playerId, player -> new AskingSettings());
    }

    public void participantDecided(String playerId) {
        _awaitingDecisionMap.remove(playerId);
        _game.getGameState().playerDecisionFinished(playerId);
        _playersWhoDecided.add(playerId);
    }

    public AwaitingDecision getAwaitingDecision(String playerId) {
        return _awaitingDecisionMap.get(playerId);
    }

    @Override
    public void sendAwaitingDecision(String playerId, AwaitingDecision awaitingDecision) {
        _awaitingDecisionMap.put(playerId, awaitingDecision);
        if (!isToBePassed(playerId))
            _game.getGameState().playerDecisionStarted(playerId, awaitingDecision);
    }

    /**
     * With many players most questions leave no choice: "Optional responses" to someone who has none. The page answers
     * them with a pass after a moment, one player after the other. When this is on, whoever runs the game passes for the
     * player instead ({@link #isToBePassed}) and the page never hears of the question. A game for two leaves it off:
     * there the moment the page waits hides from the opponent that the player had nothing to play.
     */
    public void setPassWithoutChoice(boolean passWithoutChoice) {
        _passWithoutChoice = passWithoutChoice;
    }

    /** Whether the player's question has no choice and is to be passed for them. */
    public boolean isToBePassed(String playerId) {
        AwaitingDecision decision = _awaitingDecisionMap.get(playerId);
        return _passWithoutChoice && decision != null && hasNoChoice(decision);
    }

    /** Takes such a question away. It does not count as something the player answered. */
    public AwaitingDecision takeToBePassed(String playerId) {
        return _awaitingDecisionMap.remove(playerId);
    }

    /** Whether a question offers no action and may be passed. */
    public static boolean hasNoChoice(AwaitingDecision decision) {
        if (decision.getDecisionType() != AwaitingDecisionType.CARD_ACTION_CHOICE)
            return false;
        String[] actions = decision.getDecisionParameters().get("actionId");
        String[] noPass = decision.getDecisionParameters().get("noPass");
        return actions != null && actions.length == 0 && (noPass == null || !"true".equals(noPass[0]));
    }

    @Override
    public void sendWarning(String playerId, String warning) {
        _warnings.put(playerId, warning);
    }

    @Override
    public boolean hasPendingDecisions() {
        return !_awaitingDecisionMap.isEmpty();
    }

    public String consumeWarning(String playerId) {
        return _warnings.remove(playerId);
    }

    public boolean hasWarning(String playerId) {
        return _warnings.containsKey(playerId);
    }

    /** Whether every player at the table has answered something. Players who are out do not count. */
    public boolean haveBothPlayersMadeAtLeastOneDecision() {
        SeatsInPlay seats = _game.getGameState().getSeatsInPlay();
        List<String> players = seats != null ? seats.getPlayersIn() : _game.getGameState().getSeatedPlayers();
        return !players.isEmpty() && _playersWhoDecided.containsAll(players);
    }

    public Set<String> getUsersPendingDecision() {
        return _awaitingDecisionMap.keySet();
    }
}
