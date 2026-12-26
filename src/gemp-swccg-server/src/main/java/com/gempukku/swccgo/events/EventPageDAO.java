package com.gempukku.swccgo.events;

import java.util.Collection;
import java.util.List;

/** What the page of one event reads (docs/event-page.md). No deck and no replay is read here, so none can get out this way. */
public interface EventPageDAO {
    /** @param id of the row, which is also what the deck finder calls the deck ("t" and the number) */
    record Entrant(int id, String player, boolean dropped, boolean deck) {
    }

    /** @param playerTwo {@code null} for a bye */
    record Match(int id, int round, String playerOne, String playerTwo, String winner) {
    }

    /**
     * A finished game with the names that the accounts have today. A name of a seat without an account is as it was at the table.
     *
     * @param winnerSide "Dark", "Light" or something else when it is not known
     */
    record Game(int id, String winner, String loser, Integer winnerId, Integer loserId, String winReason, String winnerSide, long start, long end) {
    }

    /** @param winnerRecording and loserRecording the ids of the replays as each of them saw the game, or {@code null} */
    record LeagueGame(Game game, String winnerRecording, String loserRecording) {
    }

    List<Entrant> entrants(String tournamentId);

    /** By round. */
    List<Match> matches(String tournamentId);

    /** Games that were played under this name of a tournament and began in this time, the earliest first; without those that were cancelled. */
    List<Game> tournamentGames(String tournamentName, long from, long to);

    /** The same for a league, by its type code. */
    List<Game> leagueGames(String leagueType);

    /** Games of the Players Championship and the Challenger League, whose replays are public. */
    List<LeagueGame> gamesById(Collection<Integer> ids);
}
