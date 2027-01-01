package com.gempukku.swccgo.db;

import java.util.Date;
import java.util.List;

/**
 * The finished games for more than two players (docs/multiplayer.md). They have their own tables, so that nothing that
 * counts the games in game_history (statistics, ratings, leagues, decks) ever sees them.
 */
public interface BigGameDAO {
    /**
     * @param playerId    the account; null for a bot
     * @param team        the seat's team, from 0; everyone alone has their own
     * @param outBecause  why the player went out; null for one who was still in at the end
     * @param recordingId the player's own replay; null for a bot
     */
    record Seat(int seat, String player, Integer playerId, int team, int place, String side, String deckName, boolean bot,
                String outBecause, String recordingId) {
    }

    /**
     * @param mode      the id of the SeatPlan mode
     * @param event     "Casual", "Casual (Private)" ...
     * @param gameSetup the options as JSON; null for none
     */
    record Game(String gameId, String mode, String formatName, String event, Date start, Date end, String gameSetup, List<Seat> seats) {
    }

    /** False when the store has no room for these games (its tables are not there yet); then nothing is recorded or shown. */
    boolean isAvailable();

    void add(Game game);

    /** The games this account sat in, newest first, each with all of its seats in seat order. */
    List<Game> gamesOf(int playerId, int start, int count);

    int countOf(int playerId);

    /** The account that owns a replay, by the name shown at the table; null when there is none. */
    Integer getRecordingOwnerId(String player, String recordingId);
}
