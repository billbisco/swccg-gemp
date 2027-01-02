package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.PlayerOrder;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The seats of a game with more than two players (docs/multiplayer.md): who is still in, which round it is, and which
 * opponent each player is facing. A game for two players has none of this: GameState holds null.
 * <p>
 * About 1,800 card files ask for "the opponent" of a player. {@link #getOpponent} answers with one player:
 * <ol>
 * <li>while the actions of a player are gathered for one opponent ({@link #facing}): that opponent; the card of somebody
 * who is not in the battle leaves the fighters each other;</li>
 * <li>in a battle, attack, duel, lightsaber combat or Force drain: the player on the other side of it; of several there
 * the one the action in progress is about, or who plays it;</li>
 * <li>while an action is being played: the opponent chosen for it, and for everyone else the player playing it;</li>
 * <li>otherwise the player whose turn it is, when that is an opponent; else, on the player's own or a partner's turn and
 * for a player who is out, the living opponent they last faced, else the next living opponent in turn order.</li>
 * </ol>
 * The answer is never null and never a partner. In 1 to 3 it goes both ways: the opponent of a player's opponent is that
 * player.
 */
public final class SeatsInPlay implements Snapshotable<SeatsInPlay> {
    private SeatPlan _plan;
    private final Set<String> _out = new LinkedHashSet<>();
    private final Set<String> _leaving = new LinkedHashSet<>();
    private final Map<String, String> _lostBecause = new LinkedHashMap<>();
    private final Map<String, Integer> _lostInRound = new HashMap<>();
    private final Map<String, String> _lastFaced = new HashMap<>();
    /** Location, draining team and drained player of each Force drain of this round. */
    private final Set<String> _drainedThisRound = new HashSet<>();
    /** Player and use of a card that activated Force in an opponent's turn, since the player's own last turn. */
    private final Map<String, Integer> _forceInOpponentsTurns = new HashMap<>();
    private boolean _teamDrainsAgain;
    private SidePayments.Order _paymentOrder = SidePayments.Order.DEFAULT;
    private boolean _partnersMayJoinAttack;
    private boolean _trueOutOfPlay;
    private Podraces _podraces = Podraces.ONE_PER_GAME;
    private boolean _everybodyElseLosesPodrace;
    private boolean _insertCardFromEachPlayer;
    private boolean _everyTurnCounted;
    private boolean _forceEachOpponentsTurn;
    private boolean _sideCardForEachOpponent;
    private boolean _presenceCountsAllies;
    private UniqueCards _uniqueCards = UniqueCards.PER_PLAYER;
    private int _round;

    // Only while actions are gathered or modifiers are built, so never part of a snapshot.
    private final transient Deque<Pair> _facing = new ArrayDeque<>();
    private final transient Deque<String[]> _onlyOpponent = new ArrayDeque<>();
    private transient String _locationTextReader;
    private transient String _watched;
    private transient boolean _watchedAsked;

    /** Two players on opposite sides of something. */
    private record Pair(String dark, String light, String subject) {
        private Pair(String dark, String light) {
            this(dark, light, null);
        }

        private String other(String playerId) {
            return playerId.equals(dark) ? light : playerId.equals(light) ? dark : null;
        }
    }

    private long _facingReads;

    /** Needed to generate snapshot. */
    public SeatsInPlay() {
    }

    public SeatsInPlay(SeatPlan plan) {
        _plan = plan;
    }

    @Override
    public void generateSnapshot(SeatsInPlay snapshot, SnapshotData snapshotData) {
        snapshot._plan = _plan;
        snapshot._out.addAll(_out);
        snapshot._leaving.addAll(_leaving);
        snapshot._lostBecause.putAll(_lostBecause);
        snapshot._lostInRound.putAll(_lostInRound);
        snapshot._lastFaced.putAll(_lastFaced);
        snapshot._drainedThisRound.addAll(_drainedThisRound);
        snapshot._forceInOpponentsTurns.putAll(_forceInOpponentsTurns);
        snapshot._teamDrainsAgain = _teamDrainsAgain;
        snapshot._paymentOrder = _paymentOrder;
        snapshot._partnersMayJoinAttack = _partnersMayJoinAttack;
        snapshot._round = _round;
        snapshot._trueOutOfPlay = _trueOutOfPlay;
        snapshot._podraces = _podraces;
        snapshot._everybodyElseLosesPodrace = _everybodyElseLosesPodrace;
        snapshot._insertCardFromEachPlayer = _insertCardFromEachPlayer;
        snapshot._everyTurnCounted = _everyTurnCounted;
        snapshot._forceEachOpponentsTurn = _forceEachOpponentsTurn;
        snapshot._sideCardForEachOpponent = _sideCardForEachOpponent;
        snapshot._presenceCountsAllies = _presenceCountsAllies;
        snapshot._uniqueCards = _uniqueCards;
    }

    public SeatPlan getPlan() {
        return _plan;
    }

    // Who is still in

    /** Still playing: neither out nor about to leave. */
    public boolean isIn(String playerId) {
        return !_out.contains(playerId) && !_leaving.contains(playerId);
    }

    /** Lost, but still at the table until the action being played is finished. */
    public boolean isLeaving(String playerId) {
        return _leaving.contains(playerId);
    }

    public List<String> getLeaving() {
        return new ArrayList<>(_leaving);
    }

    public void startLeaving(String playerId, String reason) {
        _leaving.add(playerId);
        _lostBecause.put(playerId, reason);
        _lostInRound.put(playerId, _round);
    }

    /** Why each player who is out lost, in the order they went out. */
    public Map<String, String> getLostBecause() {
        return new LinkedHashMap<>(_lostBecause);
    }

    /** Who came in which place, when these players have won. */
    public List<FinishOrder.Place> getFinishOrder(List<String> winners) {
        return FinishOrder.of(_plan, winners, new ArrayList<>(_lostBecause.keySet()));
    }

    /** The same as one line for the log, with when and why each player went out. */
    public String describeFinish(List<String> winners) {
        return FinishOrder.describe(getFinishOrder(winners), _lostBecause, _lostInRound);
    }

    public void left(String playerId) {
        _leaving.remove(playerId);
        _out.add(playerId);
    }

    public List<String> getPlayersIn() {
        List<String> players = _plan.getPlayers();
        players.removeIf(player -> !isIn(player));
        return players;
    }

    /** The turn order: every player who has not left the table. */
    public PlayerOrder getPlayerOrder() {
        return new PlayerOrder(_plan.getPlayers(), _out);
    }

    /** The teams that still have a player in. */
    public Set<Integer> getTeamsIn() {
        Set<Integer> teams = new LinkedHashSet<>();
        for (String player : getPlayersIn())
            teams.add(_plan.getSeat(player).getTeam());
        return teams;
    }

    public List<String> getTeam(int team) {
        List<String> players = _plan.getPlayers();
        players.removeIf(player -> _plan.getSeat(player).getTeam() != team);
        return players;
    }

    /** Every opponent still in, the next in turn order first. */
    public List<String> getOpponents(String playerId) {
        List<String> opponents = _plan.getOpponents(playerId);
        opponents.removeIf(opponent -> !isIn(opponent));
        return opponents;
    }

    public boolean areOpponents(String playerId, String otherPlayerId) {
        return playerId != null && otherPlayerId != null
                && _plan.getSeat(playerId).getTeam() != _plan.getSeat(otherPlayerId).getTeam();
    }

    // Rounds

    public int getRound() {
        return _round;
    }

    /** Called when a turn starts. A new round starts when the turn comes back to an earlier seat; the first is round 1. */
    public void turnPasses(String fromPlayerId, String toPlayerId) {
        _forceInOpponentsTurns.keySet().removeIf(use -> use.startsWith(toPlayerId + "|"));
        if (_plan.getSeat(toPlayerId).getIndex() <= _plan.getSeat(fromPlayerId).getIndex()) {
            _round++;
            _drainedThisRound.clear();
        }
    }

    // Cards that activate or retrieve Force, or make somebody lose Force, "during opponent's turn" or "once per turn": in the
    // turns of others once between two turns of the player, unless the table chose otherwise

    public void usedForForceInOthersTurn(String playerId, String use) {
        _forceInOpponentsTurns.merge(playerId + "|" + use, 1, Integer::sum);
    }

    /** @param times how often the card may do it in one turn */
    public boolean mayUseForForceInOthersTurn(String playerId, String use, int times) {
        return _forceEachOpponentsTurn || _forceInOpponentsTurns.getOrDefault(playerId + "|" + use, 0) < times;
    }

    // Force drains: a team drains the same player at most once a round from one location, unless the table chose otherwise

    /** The table option "Force drains: no limit": each partner may drain the same player from the same location. */
    public void setTeamDrainsAgain(boolean teamDrainsAgain) {
        _teamDrainsAgain = teamDrainsAgain;
    }

    public void forceDrained(PhysicalCard location, String playerId, String opponent) {
        _drainedThisRound.add(drain(location, playerId, opponent));
    }

    /** Whether the player or a partner drained this opponent from the location this round, and that is the limit. */
    public boolean isForceDrainedThisRound(PhysicalCard location, String playerId, String opponent) {
        return !_teamDrainsAgain && _drainedThisRound.contains(drain(location, playerId, opponent));
    }

    /** Whether the limit leaves an opponent for the player to drain: the one looked at ({@link #facing}), else any. */
    public boolean canBeForceDrained(PhysicalCard location, String playerId) {
        readsFacing();
        for (Pair pair : _facing) {
            if (pair.other(playerId) != null)
                return !isForceDrainedThisRound(location, playerId, pair.other(playerId));
        }
        return getOpponents(playerId).stream().anyMatch(opponent -> !isForceDrainedThisRound(location, playerId, opponent));
    }

    private String drain(PhysicalCard location, String playerId, String opponent) {
        return location.getPermanentCardId() + " " + _plan.getSeat(playerId).getTeam() + " " + opponent;
    }

    // Table options for battles (docs/multiplayer-battles.md)

    /** Who of a side has the first choice when attrition and battle damage are paid. */
    public SidePayments.Order getPaymentOrder() {
        return _paymentOrder;
    }

    public void setPaymentOrder(SidePayments.Order order) {
        _paymentOrder = order;
    }

    /** Whether partners of an attacker who have cards there are asked to join the attack. */
    public boolean isPartnersMayJoinAttack() {
        return _partnersMayJoinAttack;
    }

    /** The table option "True out of play": anybody's card out of play stops everybody, not only its owner. */
    public void setTrueOutOfPlay(boolean trueOutOfPlay) {
        _trueOutOfPlay = trueOutOfPlay;
    }

    public boolean isTrueOutOfPlay() {
        return _trueOutOfPlay;
    }

    // Table options for single cards (docs/multiplayer-special-cards.md)

    /** How many Podraces a game may see; there is always only one at a time. */
    public enum Podraces {
        /** One in the whole game. */
        ONE_PER_GAME,
        /** One for each player who has a copy of the card. */
        ONE_PER_PLAYER,
        /** No limit. */
        UNLIMITED
    }

    public Podraces getPodraces() {
        return _podraces;
    }

    public void setPodraces(Podraces podraces) {
        _podraces = podraces;
    }

    /** Whether everybody who is not on the winner's team loses a Podrace, instead of one player. */
    public boolean isEverybodyElseLosesPodrace() {
        return _everybodyElseLosesPodrace;
    }

    public void setEverybodyElseLosesPodrace(boolean everybodyElse) {
        _everybodyElseLosesPodrace = everybodyElse;
    }

    /** Whether different players may each have an 'insert' card of one name in the same Reserve Deck. */
    public boolean isInsertCardFromEachPlayer() {
        return _insertCardFromEachPlayer;
    }

    public void setInsertCardFromEachPlayer(boolean fromEachPlayer) {
        _insertCardFromEachPlayer = fromEachPlayer;
    }

    /** Whether Visage Of The Emperor and Mournful Roar cost Force at the end of every player's turn, as printed. */
    public boolean isEveryTurnCounted() {
        return _everyTurnCounted;
    }

    public void setEveryTurnCounted(boolean everyTurn) {
        _everyTurnCounted = everyTurn;
    }

    /** Whether cards with Force "during opponent's turn" or "once per turn" work in the turn of each other player, not once between two turns of their owner. */
    public boolean isForceEachOpponentsTurn() {
        return _forceEachOpponentsTurn;
    }

    public void setForceEachOpponentsTurn(boolean eachTurn) {
        _forceEachOpponentsTurn = eachTurn;
    }

    /** Whether a card on one player's side of the table (Goo Nee Tay) works against each opponent, not only that player. */
    public boolean isSideCardForEachOpponent() {
        return _sideCardForEachOpponent;
    }

    public void setSideCardForEachOpponent(boolean eachOpponent) {
        _sideCardForEachOpponent = eachOpponent;
    }

    /** Whether Jedi Presence and Dark Jedi Presence also double the power of allies in the battle, not only their player's own characters (#1908). */
    public boolean isPresenceCountsAllies() {
        return _presenceCountsAllies;
    }

    public void setPresenceCountsAllies(boolean countsAllies) {
        _presenceCountsAllies = countsAllies;
    }

    /** How many of the same unique card may be on table. */
    public enum UniqueCards {
        /** One for each player. */
        PER_PLAYER,
        /** One for each team; only with teams. */
        PER_TEAM,
        /** One for the whole table, as in a game for two. */
        ONE_FOR_ALL,
        /** No limit, not even for one player. */
        UNLIMITED
    }

    public UniqueCards getUniqueCards() {
        return _uniqueCards;
    }

    public void setUniqueCards(UniqueCards uniqueCards) {
        _uniqueCards = uniqueCards;
    }

    public void setPartnersMayJoinAttack(boolean mayJoin) {
        _partnersMayJoinAttack = mayJoin;
    }

    /** These options by the ids and values the hall uses (GameOptions), for the page to show; those about teams only with teams. */
    public Map<String, String> getTableRules() {
        Map<String, String> rules = new LinkedHashMap<>();
        rules.put("battlePayments", _paymentOrder == SidePayments.Order.FIXED ? "fixed" : _paymentOrder == SidePayments.Order.LAST_PAYER_FIRST ? "lastPayer" : "mostPaid");
        if (_plan.getMode().isTeams()) {
            rules.put("teamForceDrains", _teamDrainsAgain ? "noLimit" : "once");
            rules.put("partnersJoinAttack", String.valueOf(_partnersMayJoinAttack));
        }
        rules.put("trueOutOfPlay", _trueOutOfPlay ? "everyone" : "owner");
        rules.put("uniqueCards", switch (_uniqueCards) {
            case PER_PLAYER -> "perPlayer";
            case PER_TEAM -> "perTeam";
            case ONE_FOR_ALL -> "oneForAll";
            case UNLIMITED -> "unlimited";
        });
        rules.put("sideCards", _sideCardForEachOpponent ? "eachOpponent" : "onePlayer");
        rules.put("everyTurnLosses", _everyTurnCounted ? "everyTurn" : "usual");
        rules.put("opponentsTurnForce", _forceEachOpponentsTurn ? "eachTurn" : "oncePerRound");
        rules.put("insertCards", _insertCardFromEachPlayer ? "eachPlayer" : "one");
        rules.put("podraces", _podraces == Podraces.UNLIMITED ? "unlimited" : _podraces == Podraces.ONE_PER_PLAYER ? "perPlayer" : "perGame");
        rules.put("podraceLosers", _everybodyElseLosesPodrace ? "everybody" : "one");
        rules.put("presenceAllies", String.valueOf(_presenceCountsAllies));
        return rules;
    }

    // Who faces whom

    public Side getSide(String playerId) {
        return _plan.getSeat(playerId).getDeckSide();
    }

    /** These two faced each other. It holds for both until they face someone else. */
    public void faced(String playerId, String opponent) {
        _lastFaced.put(playerId, opponent);
        _lastFaced.put(opponent, playerId);
    }

    /** The same for a card that means only this opponent: also "opponent's turn" is only that player's turn. */
    public <T> T facingOnly(String playerId, String opponent, Supplier<T> computation) {
        _onlyOpponent.push(new String[]{playerId, opponent});
        try {
            return facing(playerId, opponent, computation);
        } finally {
            _onlyOpponent.pop();
        }
    }

    /** Whether the player whose turn it is counts as "opponent" for this player. */
    public boolean isOpponentsTurn(GameState gameState, String playerId) {
        String current = gameState.getCurrentPlayerId();
        String[] only = _onlyOpponent.peek();
        return areOpponents(playerId, current) && (only == null || !only[0].equals(playerId) || only[1].equals(current));
    }

    /**
     * Computes something as if these two players faced each other, for example the actions a player has against one
     * opponent.
     */
    public <T> T facing(String playerId, String opponent, Supplier<T> computation) {
        Pair pair = pair(playerId, opponent);
        _facing.push(new Pair(pair.dark, pair.light, playerId));
        try {
            return computation.get();
        } finally {
            _facing.pop();
        }
    }

    /** Runs the computation and tells if a card asked for the opponent of this player meanwhile. */
    public boolean asksForOpponent(String playerId, Runnable computation) {
        String watchedBefore = _watched;
        boolean askedBefore = _watchedAsked;
        _watched = playerId;
        _watchedAsked = false;
        try {
            computation.run();
            return _watchedAsked;
        } finally {
            _watchedAsked = askedBefore || (_watchedAsked && playerId.equals(watchedBefore));
            _watched = watchedBefore;
        }
    }

    /** A card asks for the opponent of this player (the engine's own questions do not count). */
    public void cardAsksForOpponent(String playerId) {
        if (playerId != null && playerId.equals(_watched))
            _watchedAsked = true;
    }

    /** Whether this player is one of the two in the battle, duel, attack, ... that goes on now. */
    public boolean isFighting(GameState gameState, String playerId) {
        BattleSides sides = getBattleGoingOn(gameState);
        if (sides != null)
            return sides.isIn(playerId);
        Pair fight = fight(gameState);
        return fight != null && fight.other(playerId) != null;
    }

    /** Tells apart the answers computed for different opponents ({@link #facing}); 0 outside of that. */
    public int getFacingId() {
        if (_facing.isEmpty())
            return 0;
        Pair pair = _facing.peek();
        return 1 + _plan.getSeat(pair.dark).getIndex() * SeatPlan.MOST_SEATS + _plan.getSeat(pair.light).getIndex();
    }

    /**
     * A location's game text is for every player on that side of it. Gathers what the text gives each player in turn;
     * {@link #readsLocationText} tells the location whose turn that is.
     */
    public <T> List<T> forEveryReader(Function<String, List<T>> locationText) {
        List<T> all = new ArrayList<>();
        for (String player : getPlayersIn()) {
            String readerBefore = _locationTextReader;
            _locationTextReader = player;
            try {
                all.addAll(locationText.apply(player));
            } finally {
                _locationTextReader = readerBefore;
            }
        }
        return all;
    }

    /** The player whose turn it is to read a location's text, or whose actions are gathered; else null. */
    public String getReaderOfLocationText() {
        return _locationTextReader != null ? _locationTextReader : _facing.isEmpty() ? null : _facing.peek().subject;
    }

    public boolean readsLocationText(String playerId) {
        return _locationTextReader == null || _locationTextReader.equals(playerId);
    }

    /**
     * Grows whenever something depends on who faces whom. An answer computed while it stood still is the same for every
     * opponent (ModifierQueryCache).
     */
    public long getFacingReads() {
        return _facingReads;
    }

    public void readsFacing() {
        _facingReads++;
    }

    /** The one opponent this player is facing now. See the class description. */
    public String getOpponent(GameState gameState, String playerId) {
        readsFacing();
        BattleSides sides = getBattleGoingOn(gameState);
        for (Pair pair : _facing) {
            String other = pair.other(playerId);
            // The card of somebody outside a battle asks who fights this player: that is not the owner of the card
            boolean ofAnOutsider = sides != null && sides.isIn(playerId) && other != null && !sides.isIn(other) && !playerId.equals(pair.subject);
            if (other != null && !ofAnOutsider)
                return other;
        }
        if (sides != null && sides.isIn(playerId))
            return getEnemy(gameState, sides, playerId);
        Pair fight = fight(gameState);
        if (fight != null && fight.other(playerId) != null)
            return fight.other(playerId);

        List<Action> actions = gameState.getGame().getActionsEnvironment().getActionsInProgress();
        for (int i = actions.size() - 1; i >= 0; i--) {
            String performer = getPerformer(actions.get(i));
            String chosen = actions.get(i).getChosenOpponent();
            if (performer == null)
                continue;
            if (performer.equals(playerId)) {
                if (chosen != null)
                    return chosen;
            }
            else if (areOpponents(playerId, performer))
                return performer;
        }
        return standing(gameState, playerId);
    }

    /** The sides of the battle, unless something else goes on in it: a duel, a lightsaber combat, a hand of sabacc. */
    private static BattleSides getBattleGoingOn(GameState gameState) {
        return gameState.getBattleState() == null || gameState.getLightsaberCombatState() != null || gameState.getDuelState() != null
                || gameState.getSabaccState() != null || gameState.getForceDrainState() != null ? null : gameState.getBattleState().getSides();
    }

    /**
     * The player of the other side of the battle whom something is about: chosen for the action in progress, or playing it.
     * Otherwise the first one still in the game; for a value of the battle each of them stands for the side.
     */
    private String getEnemy(GameState gameState, BattleSides sides, String playerId) {
        List<String> enemies = sides.enemiesOf(playerId);
        if (enemies.size() == 1)
            return enemies.get(0);
        List<Action> actions = gameState.getGame().getActionsEnvironment().getActionsInProgress();
        for (int i = actions.size() - 1; i >= 0; i--) {
            String performer = getPerformer(actions.get(i));
            if (enemies.contains(performer))
                return performer;
            if (playerId.equals(performer) && enemies.contains(actions.get(i).getChosenOpponent()))
                return actions.get(i).getChosenOpponent();
        }
        return enemies.stream().filter(this::isIn).findFirst().orElse(enemies.get(0));
    }

    /** Whom a player can choose when a card says "opponent": in a battle somebody of the other side, otherwise every opponent. */
    public List<String> getOpponentsToChoose(GameState gameState, String playerId) {
        List<String> opponents = getOpponents(playerId);
        BattleSides sides = getBattleGoingOn(gameState);
        if (sides != null && sides.isIn(playerId))
            opponents.retainAll(sides.enemiesOf(playerId));
        return opponents;
    }

    private static final Pattern OPPONENT = Pattern.compile("<div.*?</div>|\\b[Oo]pponent\\b");

    /**
     * Cards say "make opponent lose 1 Force"; the game log says which one, where that is certain: the one chosen for the
     * action that goes on, or the last one left. Not in a fight: some of what is played there works against every
     * opponent. Links to cards keep their words.
     */
    public String nameOpponent(GameState gameState, String message) {
        if (message == null || !message.contains("pponent"))
            return message;
        String performer = null, opponent = null;
        List<Action> actions = gameState.getGame().getActionsEnvironment().getActionsInProgress();
        for (int i = actions.size() - 1; i >= 0 && opponent == null; i--) {
            if (performer == null)
                performer = getPerformer(actions.get(i));
            if (performer != null && performer.equals(getPerformer(actions.get(i))))
                opponent = actions.get(i).getChosenOpponent();
        }
        // Somebody else's sentence: their opponent is not the one of the action
        if (performer == null || getPlayersIn().stream().anyMatch(player -> message.startsWith(player + " ")) && !message.startsWith(performer + " "))
            return message;
        if (opponent == null && getOpponents(performer).size() == 1)
            opponent = getOpponents(performer).get(0);
        if (opponent == null)
            return message;
        String name = opponent;
        return OPPONENT.matcher(message).replaceAll(found -> Matcher.quoteReplacement(found.group().startsWith("<") ? found.group() : name));
    }

    /** The two sides of what is going on now: the player in this seat, with a player of each side when there is one. */
    public String getPlayer(GameState gameState, Side side) {
        readsFacing();
        Pair pair = _facing.isEmpty() ? fight(gameState) : _facing.peek();
        if (pair == null) {
            String acting = gameState.getCurrentPlayerId();
            List<Action> actions = gameState.getGame().getActionsEnvironment().getActionsInProgress();
            for (int i = actions.size() - 1; i >= 0; i--) {
                if (getPerformer(actions.get(i)) != null) {
                    acting = getPerformer(actions.get(i));
                    break;
                }
            }
            if (acting == null)
                acting = _plan.getPlayers().get(0);
            pair = pair(acting, getOpponent(gameState, acting));
        }
        return side == Side.DARK ? pair.dark : pair.light;
    }

    /** The first player has the side of their own deck; the other has the opposite, also when both decks are one side. */
    private Pair pair(String playerId, String opponent) {
        return getSide(playerId) == Side.DARK ? new Pair(playerId, opponent) : new Pair(opponent, playerId);
    }

    /** A required trigger has no performing player, but its card's player can have chosen an opponent for it. */
    private static String getPerformer(Action action) {
        return action.getPerformingPlayer() != null ? action.getPerformingPlayer() : action.getOpponentChooser();
    }

    private Pair fight(GameState gameState) {
        if (gameState.getLightsaberCombatState() != null)
            return fight(gameState.getLightsaberCombatState().getDarkPlayer(), gameState.getLightsaberCombatState().getLightPlayer());
        if (gameState.getDuelState() != null)
            return fight(gameState.getDuelState().getDarkPlayer(), gameState.getDuelState().getLightPlayer());
        if (gameState.getSabaccState() != null)
            return fight(gameState.getSabaccState().getDarkPlayer(), gameState.getSabaccState().getLightPlayer());
        if (gameState.getForceDrainState() != null)
            return pair(gameState.getForceDrainState().getPlayerId(), gameState.getForceDrainState().getOpponent());
        if (gameState.getBattleState() != null)
            return battle(gameState, gameState.getBattleState());
        if (gameState.getAttackState() != null) {
            String attacker = gameState.getAttackState().getAttackerOwner();
            String defender = gameState.getAttackState().getDefenderOwner();
            if (areOpponents(attacker, defender))
                return pair(attacker, defender);
        }
        return null;
    }

    /** Of several players on a side the one who plays something now stands for it. */
    private Pair battle(GameState gameState, BattleState battle) {
        BattleSides sides = battle.getSides();
        if (sides.getPlayers().size() > 2) {
            List<Action> actions = gameState.getGame().getActionsEnvironment().getActionsInProgress();
            for (int i = actions.size() - 1; i >= 0; i--) {
                String performer = getPerformer(actions.get(i));
                if (performer != null && sides.isIn(performer)) {
                    String enemy = getEnemy(gameState, sides, performer);
                    return sides.sideOf(performer).contains(battle.getDarkPlayer()) ? new Pair(performer, enemy) : new Pair(enemy, performer);
                }
            }
        }
        return fight(battle.getDarkPlayer(), battle.getLightPlayer());
    }

    private Pair fight(String dark, String light) {
        return new Pair(dark, light);
    }

    private String standing(GameState gameState, String playerId) {
        String current = gameState.getCurrentPlayerId();
        if (current != null && areOpponents(playerId, current) && isIn(current))
            return current;
        String lastFaced = _lastFaced.get(playerId);
        if (lastFaced != null && isIn(lastFaced))
            return lastFaced;
        List<String> opponents = getOpponents(playerId);
        return opponents.isEmpty() ? _plan.getOpponents(playerId).get(0) : opponents.get(0);
    }

    /** See GameState.getFirstToRespond. */
    public String getFirstToRespond(GameState gameState, String playerId) {
        BattleSides sides = getBattleGoingOn(gameState);
        if (sides != null && sides.isIn(playerId))
            return getEnemy(gameState, sides, playerId);
        Pair fight = fight(gameState);
        if (fight != null && fight.other(playerId) != null)
            return fight.other(playerId);
        List<Action> actions = gameState.getGame().getActionsEnvironment().getActionsInProgress();
        for (int i = actions.size() - 1; i >= 0; i--) {
            if (playerId.equals(actions.get(i).getPerformingPlayer()) && actions.get(i).getChosenOpponent() != null)
                return actions.get(i).getChosenOpponent();
        }
        List<String> opponents = getOpponents(playerId);
        return opponents.isEmpty() ? _plan.getOpponents(playerId).get(0) : opponents.get(0);
    }
}
