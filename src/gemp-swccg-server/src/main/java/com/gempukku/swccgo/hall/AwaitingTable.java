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
    /** The seats of a table for more than two players; null for a table for two, which works as it always has. */
    private TableSeats _seats;
    private String _tableId;
    /** Who may join an invite-only table, besides the one who opened it. */
    private final List<String> _invitees = new ArrayList<String>();
    /** Who may watch the game of a private table; empty when nobody may. */
    private List<String> _watchers = Collections.emptyList();
    /** Whoever opened the table: may come back to it; null for a table that a finished game opened. */
    private String _openedBy;

    /** A deck for whoever joins, if they want it; else null. */
    private SwccgDeck _offeredDeck;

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

    public CollectionType getCollection() { return _collectionType; }

    /** A table for two with the same settings, people and decks. */
    AwaitingTable rematch() {
        AwaitingTable table = new AwaitingTable(_swccgFormat, _collectionType, null, null, _tableDesc, _isPrivate, _isInviteOnly, _gameTimer);
        table._startingCredits = _startingCredits;
        table._gameSetup = _gameSetup;
        table.setWatchers(_watchers);
        for (SwccgGameParticipant player : _players.values())
            table.addPlayer(player);
        return table;
    }

    /** A table with the same settings and bots, and nobody in the people's seats. With several people it is for them only. */
    AwaitingTable again(String tableId, com.gempukku.swccgo.game.SwccgCardBlueprintLibrary library, boolean anySide) throws HallException {
        List<String> people = _seats.getPeople();
        AwaitingTable table = new AwaitingTable(_swccgFormat, _collectionType, null, null,
                _tableDesc, _isPrivate, _isInviteOnly || people.size() > 1, _gameTimer);
        table._startingCredits = _startingCredits;
        table._gameSetup = _gameSetup;
        TableSeats seats = new TableSeats(_seats.getMode(), anySide, _seats.isNoDuplicates(), library);
        for (int i = 0; i < _seats.size(); i++)
            if (_seats.get(i).isBot())
                seats.seatBot(i, _seats.get(i).getBotSkill(), _seats.get(i).getDeck());
        table.setSeats(tableId, seats);
        if (table._isInviteOnly) {
            table.invite(people);
            table.invite(_invitees);
        }
        table.setWatchers(_watchers);
        return table;
    }

    void setStartingCredits(int credits) {
        _startingCredits = credits;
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

    /** Whether this invite-only table is for this player: one of those invited, or who opened it. Letter case doesn't count. */
    public boolean isInvitee(String playerName) {
        return _isInviteOnly && playerName != null
                && (playerName.trim().equalsIgnoreCase(_openedBy) || contains(_invitees, playerName.trim()));
    }

    /** Those invited, without who opened the table. */
    public List<String> getInvitees() {
        return Collections.unmodifiableList(_invitees);
    }

    /** Invites more players. */
    void invite(Collection<String> players) {
        for (String player : players)
            if (!contains(_invitees, player))
                _invitees.add(player);
    }

    void setOpenedBy(String playerName) {
        _openedBy = playerName;
    }

    /** Who may watch the game although the table is private. */
    public List<String> getWatchers() {
        return _watchers;
    }

    void setWatchers(List<String> watchers) {
        _watchers = List.copyOf(watchers);
    }

    private static boolean contains(List<String> names, String name) {
        return names.stream().anyMatch(name::equalsIgnoreCase);
    }

    public HallGameTimer getGameTimer() {
        return _gameTimer;
    }

    /** Makes this a table for more than two players. Its people and bots are in the seats, never in {@link #addPlayer}. */
    public void setSeats(String tableId, TableSeats seats) {
        _tableId = tableId;
        _seats = seats;
    }

    /** The id of a table with seats; null for a table for two. */
    public String getTableId() {
        return _tableId;
    }

    /** The seats, or null for a table for two. */
    public TableSeats getSeats() {
        return _seats;
    }

    public boolean addPlayer(SwccgGameParticipant player) {
        _players.put(player.getPlayerId(), player);
        return _players.size() == _capacity;
    }

    /** @return true when nobody is left, so the table closes; a table with only bots left has nobody */
    public boolean removePlayer(String playerId) {
        if (_seats != null) {
            _seats.removePerson(playerId);
            return _seats.getPeople().isEmpty();
        }
        _players.remove(playerId);
        return _players.isEmpty();
    }

    /** Whether this person sits here. Bots don't count at a table with seats: another table's bot has the same name. */
    public boolean hasPlayer(String playerId) {
        if (_seats != null)
            return _seats.getPeople().contains(playerId);
        return _players.containsKey(playerId);
    }

    public List<String> getPlayerNames() {
        if (_seats != null)
            return _seats.getPeople();
        return new LinkedList<String>(_players.keySet());
    }

    /** Everyone seated; in seat order at a table with seats. */
    public Set<SwccgGameParticipant> getPlayers() {
        if (_seats != null)
            return Collections.unmodifiableSet(new LinkedHashSet<SwccgGameParticipant>(_seats.getParticipants()));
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

    /** The saved game this table continues, or null for a new game. */
    private String _continueGameId;

    public void setContinueGameId(String gameId) {
        _continueGameId = gameId;
    }

    public String getContinueGameId() {
        return _continueGameId;
    }

    /** The save cannot be continued, so joining starts the pairing again from the beginning. */
    private boolean _restartFromBeginning;

    public void setRestartFromBeginning(boolean restartFromBeginning) {
        _restartFromBeginning = restartFromBeginning;
    }

    public boolean isRestartFromBeginning() {
        return _restartFromBeginning;
    }

    public void setTableDesc(String tableDesc) {
        _tableDesc = tableDesc;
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

    void offerDeck(SwccgDeck deck) {
        _offeredDeck = deck;
    }

    public SwccgDeck getOfferedDeck() {
        return _offeredDeck;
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
