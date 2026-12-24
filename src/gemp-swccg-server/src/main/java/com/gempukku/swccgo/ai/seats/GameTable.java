package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.common.AiBoardAnalyzer;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.SeatsInPlay;

import java.util.Collections;
import java.util.List;

/** What a bot needs to know about a running game to choose between opponents. */
class GameTable implements OpponentPicker.TableFacts {
    private final SwccgGame _game;

    GameTable(SwccgGame game) {
        _game = game;
    }

    /** Everyone who sat down, in turn order, also players who are out by now. */
    List<String> getPlayers() {
        return _game.getGameState().getSeatedPlayers();
    }

    /** The players on this player's team, without the player; out or not, their cards are not to be harmed. */
    List<String> getTeammates(String player) {
        SeatsInPlay seats = _game.getGameState().getSeatsInPlay();
        return seats == null ? Collections.<String>emptyList() : seats.getPlan().getTeammates(player);
    }

    /** Every opponent still in the game, starting with the next player in turn order after this one. */
    List<String> getOpponents(String player) {
        SeatsInPlay seats = _game.getGameState().getSeatsInPlay();
        return seats == null ? Collections.singletonList(_game.getOpponent(player)) : seats.getOpponents(player);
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

    /** The location with this number on the page, or null. */
    PhysicalCard locationAt(int index) {
        for (PhysicalCard location : _game.getGameState().getTopLocations())
            if (location.getLocationZoneIndex() == index)
                return location;
        return null;
    }

    /** The location this card is or is at, or null. */
    PhysicalCard locationOf(PhysicalCard card) {
        return card == null || card.getZone() == Zone.LOCATIONS ? card
                : _game.getModifiersQuerying().getLocationThatCardIsAt(_game.getGameState(), card);
    }

    PhysicalCard findCard(String cardId) {
        int id = SafeAnswers.number(new String[]{cardId}, -1);
        return id < 0 ? null : _game.getGameState().findCardById(id);
    }
}
