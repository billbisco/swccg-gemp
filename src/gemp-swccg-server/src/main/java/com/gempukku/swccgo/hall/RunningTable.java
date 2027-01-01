package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.league.LeagueSeriesData;

import java.util.HashMap;
import java.util.Map;

public class RunningTable {
    private SwccgGameMediator _swccgGameMediator;
    private String _formatName;
    private String _tournamentName;
    private String _tableDesc;
    private League _league;
    private LeagueSeriesData _leagueSerie;
    private SeatPlan _seatPlan;
    private AwaitingTable _startedFrom;
    private String _againTableId;
    private AwaitingTable _rematchTable;
    private final Map<String, Long> _wantRematch = new HashMap<>();
    private final Map<String, Long> _seenAtEnd = new HashMap<>();
    private String _rematchGameId;
    private final long _startedAt = System.currentTimeMillis();

    public RunningTable(SwccgGameMediator swccgGameMediator, String formatName, String tournamentName, String tableDesc, League league, LeagueSeriesData leagueSerie) {
        _swccgGameMediator = swccgGameMediator;
        _formatName = formatName;
        _tournamentName = tournamentName;
        _tableDesc = tableDesc;
        _league = league;
        _leagueSerie = leagueSerie;
    }

    public String getFormatName() {
        return _formatName;
    }

    public SwccgGameMediator getSwccgoGameMediator() {
        return _swccgGameMediator;
    }

    public String getTournamentName() {
        return _tournamentName;
    }

    public String getTableDesc() {
        return _tableDesc;
    }

    public League getLeague() {
        return _league;
    }

    public LeagueSeriesData getLeagueSerie() {
        return _leagueSerie;
    }

    /** Who sits where in a game for more than two players; null in a game for two. */
    public SeatPlan getSeatPlan() {
        return _seatPlan;
    }

    public void setSeatPlan(SeatPlan seatPlan) {
        _seatPlan = seatPlan;
    }

    /** The table for more than two players this game was started from: its settings, decks and bots, for another game. */
    public AwaitingTable getStartedFrom() {
        return _startedFrom;
    }

    public void setStartedFrom(AwaitingTable startedFrom) {
        _startedFrom = startedFrom;
    }

    /** The table somebody opened with "Play again"; the others sit down there. */
    public String getAgainTableId() {
        return _againTableId;
    }

    public void setAgainTableId(String tableId) {
        _againTableId = tableId;
    }

    /** The table for two this game was started from, when its two people may play it again (HallServer.rematch); else null. */
    public AwaitingTable getRematchTable() {
        return _rematchTable;
    }

    public void setRematchTable(AwaitingTable rematchTable) {
        _rematchTable = rematchTable;
    }

    /** Who asks for a rematch, and when they last did. */
    Map<String, Long> getWantRematch() {
        return _wantRematch;
    }

    /** Whose page still showed the end of the game, and when it last asked. */
    Map<String, Long> getSeenAtEnd() {
        return _seenAtEnd;
    }

    String getRematchGameId() {
        return _rematchGameId;
    }

    void setRematchGameId(String gameId) {
        _rematchGameId = gameId;
    }

    public long getStartedAt() {
        return _startedAt;
    }
}
