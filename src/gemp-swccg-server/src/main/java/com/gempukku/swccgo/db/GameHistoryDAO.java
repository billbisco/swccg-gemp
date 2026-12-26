package com.gempukku.swccgo.db;

import com.gempukku.swccgo.db.vo.GameHistoryEntry;
import com.gempukku.swccgo.db.vo.StoredLeagueGame;
import com.gempukku.swccgo.game.Player;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface GameHistoryDAO {
    public void addGameHistory(String winner, String loser, String winReason, String loseReason, String winRecordingId, String loseRecordingId, String formatName, String tournament, String winnerDeckName, String loserDeckName, String winnerDeckArchetype, String loserDeckArchetype, String winningSide, String darkDeckString, String lightDeckString, String leagueType, String sealedLeagueType, Date startDate, Date endDate);

    /** As above, plus the game's setup JSON (#116); null or empty means the format's defaults. */
    default void addGameHistory(String winner, String loser, String winReason, String loseReason, String winRecordingId, String loseRecordingId, String formatName, String tournament, String winnerDeckName, String loserDeckName, String winnerDeckArchetype, String loserDeckArchetype, String winningSide, String darkDeckString, String lightDeckString, String leagueType, String sealedLeagueType, Date startDate, Date endDate, String gameSetup) {
        addGameHistory(winner, loser, winReason, loseReason, winRecordingId, loseRecordingId, formatName, tournament, winnerDeckName, loserDeckName, winnerDeckArchetype, loserDeckArchetype, winningSide, darkDeckString, lightDeckString, leagueType, sealedLeagueType, startDate, endDate);
    }

    /** The id of the game_history row just inserted on this thread, or 0 when the store does not report one. */
    default int takeLastInsertedGameId() {
        return 0;
    }

    public List<GameHistoryEntry> getGameHistoryForPlayer(Player player, int start, int count);

    /**
     * The account id of the player who sat at the table as {@code tableName} in the game whose replay for that seat is
     * {@code recordingId} (swccg-guild/work#264). Null when the game or the account is unknown (bots, guests).
     */
    default Integer getRecordingOwnerId(String tableName, String recordingId) {
        return null;
    }

    public int getGameHistoryForPlayerCount(Player player);

    /** The decks and both replays for one game_history row, or null. */
    default StoredLeagueGame getStoredGame(int id) {
        return null;
    }

    /** The player's games matching the filter, newest first. */
    public List<GameHistoryEntry> getGameHistoryForPlayer(Player player, GameHistoryFilter filter, int start, int count);

    /** How many of the player's games match the filter. */
    public int getGameHistoryForPlayerCount(Player player, GameHistoryFilter filter);

    /** Formats the player has games in, most played first. */
    public List<String> getGameHistoryFormats(Player player);

    /** Leagues and tournaments the player has games in, most recent first. */
    public List<String> getGameHistoryEvents(Player player, int limit);

    /** The UTC days (days since 1970) on which each account ended a game, bots and guests left out. Each day once. */
    default Map<Integer, java.util.SortedSet<Long>> getDaysPlayed() {
        return Map.of();
    }

    public int getActivePlayersCount();

    public int getActivePlayersCount(long from, long duration);

    public int getGamesPlayedCount();

    public int getGamesPlayedCount(long from, long duration);

    public Map<String, Integer> getCasualGamesPlayedPerFormat(long from, long duration);

    public List<PlayerStatistic> getCasualPlayerStatistics(Player player);

    public List<PlayerStatistic> getCompetitivePlayerStatistics(Player player);

    List<LeagueDecklistEntry> getLeagueDecklists(String leagueId);
}
