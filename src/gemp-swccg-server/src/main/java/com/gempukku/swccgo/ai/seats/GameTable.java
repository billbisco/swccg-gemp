package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.common.DrawLimit;
import com.gempukku.swccgo.ai.common.AiBoardAnalyzer;
import com.gempukku.swccgo.ai.common.AiCardHelper;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;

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

    @Override
    public float getLossPerPoint(String player) {
        GameState state = _game.getGameState();
        BattleState battle = state.getBattleState();
        float least = Float.POSITIVE_INFINITY;
        if (battle == null)
            return least;
        for (PhysicalCard card : Filters.filterActive(_game, null, Filters.and(Filters.owner(player), Filters.participatingInBattle, Filters.mayBeForfeited)))
            least = Math.min(least, (AiCardHelper.getModifiedPower(_game, card) + AiCardHelper.getAbility(card)) / (float) Math.max(1, AiCardHelper.getModifiedForfeit(_game, card)));
        int lifeForce = getLifeForce(player);
        // One Force hurts more the fewer are left
        if (lifeForce > 0 && battle.getBattleDamageRemaining(_game, player) > 0)
            least = Math.min(least, 1 + 10f / lifeForce);
        return least;
    }

    /**
     * The Force the player may expect to lose until their next turn: what opponents drain at the locations they control,
     * all of it for the player with the least Life Force (bots drain that one), else their share; and Visage Of The Emperor,
     * which costs everybody 1 at the end of each player's turn.
     */
    int getThreat(String player) {
        GameState state = _game.getGameState();
        float drains = 0;
        for (PhysicalCard location : state.getTopLocations())
            for (String opponent : getOpponents(player))
                if (Filters.controls(opponent).accepts(_game, location))
                    drains += _game.getModifiersQuerying().getForceDrainAmount(state, location, opponent);
        int weaker = 0;
        for (String opponent : getOpponents(player))
            weaker += getLifeForce(opponent) < getLifeForce(player) ? 1 : 0;
        int visages = Filters.filterActive(_game, null, Filters.Visage_Of_The_Emperor).size();
        return Math.round(weaker == 0 ? drains : drains / 2) + visages * state.getSeatsInPlay().getPlayersIn().size();
    }

    boolean isEndless(String player) {
        return DrawLimit.isEndless(_game.getGameState(), player);
    }

    int getHandSize(String player) {
        return _game.getGameState().getHand(player).size();
    }

    @Override
    public float getAverageDestiny(String player) {
        List<PhysicalCard> cards = _game.getGameState().getReserveDeck(player);
        float sum = 0;
        for (PhysicalCard card : cards)
            sum += Math.max(0, AiCardHelper.getDestiny(card));
        return cards.isEmpty() ? -1 : sum / cards.size();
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
