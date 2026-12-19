package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.league.LeagueSeriesData;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.*;

public class AwaitingTable {
    private CollectionType _collectionType;
    private SwccgFormat _swccgFormat;
    private League _league;
    private LeagueSeriesData _leagueSeries;
    private String _tableDesc;
    private Map<String, SwccgGameParticipant> _players = new HashMap<String, SwccgGameParticipant>();
    private boolean _isPrivate;
    private boolean _isInviteOnly;
    private HallGameTimer _gameTimer;
    private int _startingCredits;
    /** The setup the table was created with (#116); the format above is already at its chosen deck size. */
    private com.gempukku.swccgo.game.setup.GameSetup _gameSetup;
    private SwccgDeck _aiDeck;
    private String _aiPlayerId;
    private String _aiSkill;
    private String _startedGameId;
    private Integer _leaguePairingId;
    private String _leagueEventName;
    private final long _createdAt = System.currentTimeMillis();

    private int _capacity = 2;

    public AwaitingTable(SwccgFormat swccgFormat, CollectionType collectionType, League league, LeagueSeriesData leagueSeries, String tableDesc, boolean isPrivate) {
        this(swccgFormat, collectionType, league, leagueSeries, tableDesc, isPrivate, false, null);
    }

    public AwaitingTable(SwccgFormat swccgFormat, CollectionType collectionType, League league, LeagueSeriesData leagueSeries,
            String tableDesc, boolean isPrivate, boolean isInviteOnly, HallGameTimer gameTimer) {
        _swccgFormat = swccgFormat;
        _startingCredits = swccgFormat.getDefaultStartingCredits();
        _collectionType = collectionType;
        _league = league;
        _leagueSeries = leagueSeries;
        _tableDesc = tableDesc;
        _isPrivate = isPrivate;
        _isInviteOnly = isInviteOnly;
        _gameTimer = gameTimer;
    }

    public int getStartingCredits() { return _startingCredits; }

    public com.gempukku.swccgo.game.setup.GameSetup getGameSetup() {
        return _gameSetup != null ? _gameSetup : com.gempukku.swccgo.game.setup.GameSetup.defaults(_swccgFormat.getBaseCode());
    }

    public void setGameSetup(com.gempukku.swccgo.game.setup.GameSetup gameSetup) {
        _gameSetup = gameSetup;
    }

    public void setStartingCredits(String value) {
        _startingCredits = com.gempukku.swccgo.game.StartingCredits.resolve(_swccgFormat, value);
    }

    public boolean isPrivate() {
        return _isPrivate;
    }

    public boolean isInviteOnly() {
        return _isInviteOnly;
    }

    /**
     * Whether {@code playerName} is the player this invite-only table was opened for. The invitee is the table
     * description (the create form stores their account name there). Names are compared case-insensitively.
     */
    public boolean isInvitee(String playerName) {
        return isInvitee(_isInviteOnly, _tableDesc, playerName);
    }

    static boolean isInvitee(boolean inviteOnly, String tableDesc, String playerName) {
        if (!inviteOnly || playerName == null || tableDesc == null)
            return false;
        return tableDesc.trim().equalsIgnoreCase(playerName.trim());
    }

    public HallGameTimer getGameTimer() {
        return _gameTimer;
    }

    public boolean addPlayer(SwccgGameParticipant player) {
        _players.put(player.getPlayerId(), player);
        return _players.size() == _capacity;
    }

    public boolean removePlayer(String playerId) {
        _players.remove(playerId);
        return _players.isEmpty();
    }

    public boolean hasPlayer(String playerId) {
        return _players.containsKey(playerId);
    }

    public List<String> getPlayerNames() {
        return new LinkedList<String>(_players.keySet());
    }

    public Set<SwccgGameParticipant> getPlayers() {
        return Collections.unmodifiableSet(new HashSet<SwccgGameParticipant>(_players.values()));
    }

    public CollectionType getCollectionType() {
        return _collectionType;
    }

    public SwccgFormat getSwccgoFormat() {
        return _swccgFormat;
    }

    public League getLeague() {
        return _league;
    }

    public LeagueSeriesData getLeagueSeries() {
        return _leagueSeries;
    }

    public void setLeaguePairing(int pairingId, String eventName) {
        _leaguePairingId = pairingId;
        _leagueEventName = eventName;
    }

    public Integer getLeaguePairingId() {
        return _leaguePairingId;
    }

    /** The league format's own clock (swccg-guild/work#1429 R1); null for every other table. */
    private Integer _leagueBankSeconds;
    private Integer _leagueDecisionSeconds;

    public void setLeagueClock(int bankSeconds, int decisionSeconds) {
        _leagueBankSeconds = bankSeconds;
        _leagueDecisionSeconds = decisionSeconds;
    }

    public Integer getLeagueBankSeconds() {
        return _leagueBankSeconds;
    }

    public Integer getLeagueDecisionSeconds() {
        return _leagueDecisionSeconds;
    }

    public String getLeagueEventName() {
        return _leagueEventName;
    }

    public void setGameTimer(HallGameTimer gameTimer) {
        _gameTimer = gameTimer;
    }

    public String getTableDesc() {
        return _tableDesc;
    }

    public void setAiPlayer(String aiPlayerId, SwccgDeck aiDeck, String aiSkill) {
        _aiPlayerId = aiPlayerId;
        _aiDeck = aiDeck;
        _aiSkill = aiSkill;
    }

    public boolean hasAi() {
        return _aiPlayerId != null;
    }

    public String getAiPlayerId() {
        return _aiPlayerId;
    }

    public SwccgDeck getAiDeck() {
        return _aiDeck;
    }

    public String getAiSkill() {
        return _aiSkill;
    }

    public void setStartedGameId(String gameId) {
        _startedGameId = gameId;
    }

    public String getStartedGameId() {
        return _startedGameId;
    }

    public long getCreatedAt() {
        return _createdAt;
    }
}
