package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameParticipant;

import java.util.List;
import java.util.Map;

public interface HallInfoVisitor {
    enum TableStatus {
        WAITING, PLAYING, FINISHED
    }

    void serverTime(String time);

    void serverTimeMs(long serverTimeMs);

    void motd(String motd);

    /** The pause banner, or empty when games may start. */
    default void pauseNotice(String notice) {
    }

    /**
     * Who may join and watch a waiting table; called after {@link #visitTable}.
     * @param invited those who may join when it is invite-only
     * @param host    whether the viewer is its host, who may invite more
     */
    default void visitTableAccess(String tableId, List<String> invited, TableAccess.Watch watch, boolean host) {
    }

    /** A waiting table has a deck for whoever joins; called after {@link #visitTable}. */
    default void visitOfferedDeck(String tableId, String deckName) {
    }

    void visitTable(String tableId, String gameId, boolean watchable, TableStatus status, String statusDescription, String formatName, String formatCode, String collectionCode, String tournamentName, String tableDesc, List<SwccgGameParticipant> playerIds, Map<String, String> deckArchetypeMap, boolean playing, String winner, boolean hidePlayer, SwccgCardBlueprintLibrary library, boolean hideDesc, boolean hideDecks, boolean hideWinner, long ageAt, String setupChips, boolean isInviteOnly, boolean invitedYou);

    /**
     * The seats of a table for more than two players, right after {@link #visitTable} for it; never called for a table
     * for two.
     * @param seatsJson see {@link HallServer} (seatsJson)
     */
    default void visitTableSeats(String tableId, String seatsJson) {
    }

    /**
     * People at a table that is played whose page has not asked for news for a while, and since when (milliseconds); called after
     * {@link #visitTable}, and only when there are any.
     */
    default void visitPlayersAway(String tableId, Map<String, Long> away) {
    }

    /** The viewer plays this game in a campaign, on the campaign's page; right after {@link #visitTable} for it. */
    default void visitCampaignTable(String tableId, String campaignPage) {
    }

    /**
     * The viewer plays this game and may leave it from the hall; right after {@link #visitTable} for it.
     * @param costs "nothing", "bet" or "game", see {@link HallServer.LeavingCosts}
     */
    default void visitLeavable(String tableId, String costs) {
    }

    void visitTournamentQueue(String tournamentQueueKey, int cost, String collectionName, String formatName, String tournamentQueueName, String tournamentPrizes,
                                     String pairingDescription, String startCondition, int playerCount, boolean playerSignedUp, boolean joinable,
                                     String formatCode, boolean playerMade, boolean isHost, boolean startable, boolean canCancel,
                                     String playersCsv, int maxPlayers, boolean readyCheck, boolean privateEvent, long createdAt,
                                     int readyCheckSecsRemaining, boolean confirmedReadyCheck,
                                     String eventType, String draftMode, String productCode, String collectionCode, boolean requiresDeck,
                                     String setupChips);

    void visitTournament(String tournamentKey, String collectionName, String formatName, String tournamentName, String pairingDescription, String tournamentStage, int round, int playerCount, boolean playerInCompetition,
                         String collectionCode, boolean decksLocked, long deckBuildEndsAt, String cubeSoloType, String formatCode,
                         String setupChips, boolean privateEvent);

    void runningPlayerGame(String gameId);
}
