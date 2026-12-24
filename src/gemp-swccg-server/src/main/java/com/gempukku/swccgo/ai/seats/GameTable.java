package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.common.AiBoardAnalyzer;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** What a bot needs to know about a running game to choose between opponents. */
class GameTable implements OpponentPicker.TableFacts {
    private final SwccgGame _game;

    GameTable(SwccgGame game) {
        _game = game;
    }

    /** Everyone in the game, in turn order. */
    List<String> getPlayers() {
        return _game.getGameState().getPlayerOrder().getAllPlayers();
    }

    /** The players on this player's team, without the player. */
    List<String> getTeammates(String player) {
        return Collections.emptyList();
    }

    /** Everyone on another team, starting with the next player in turn order after this one. */
    List<String> getOpponents(String player) {
        List<String> players = getPlayers();
        List<String> teammates = getTeammates(player);
        List<String> opponents = new ArrayList<>();
        int own = players.indexOf(player);
        for (int step = 1; step < players.size(); step++) {
            String other = players.get((own + step) % players.size());
            if (!teammates.contains(other))
                opponents.add(other);
        }
        return opponents;
    }

    @Override
    public float getPower(String player, PhysicalCard location) {
        if (location != null)
            return AiBoardAnalyzer.getPowerAtLocation(_game, player, location);
        float power = 0;
        for (PhysicalCard each : _game.getGameState().getTopLocations())
            power += AiBoardAnalyzer.getPowerAtLocation(_game, player, each);
        return power;
    }

    @Override
    public int getLifeForce(String player) {
        return _game.getGameState().getPlayerLifeForce(player);
    }

    PhysicalCard findCard(String cardId) {
        int id = SafeAnswers.number(new String[]{cardId}, -1);
        return id < 0 ? null : _game.getGameState().findCardById(id);
    }
}
