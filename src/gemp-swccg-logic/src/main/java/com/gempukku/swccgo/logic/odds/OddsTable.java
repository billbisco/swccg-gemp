package com.gempukku.swccgo.logic.odds;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.stakes.Stakes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Settings and state of a game played as Never Tell Me The Odds rather than a normal game of the card game.
 *
 * <p>Light against Dark at three exterior Endor sites in a row. Each player inserts Never Tell Me The Odds or 3,720 To 1
 * in the other's Reserve Deck; when it reaches the top, up to the three lowest destiny numbers of each player's
 * characters on table are totaled and the lower total loses the difference. So the first three characters each add to
 * a total, and after that every low number pulls it down. Droids have high numbers but no ability, so only the other
 * characters can Force drain or stop a drain; a few characters (Luke Skywalker, Jedi Knight; Emperor Palpatine; Tech
 * Mo'r) have both. The printed rules and card texts apply. What is different from the card game:</p>
 * <ul>
 *   <li>No battles. Characters leave by a Timer Mine, a weapon fired with Sniper or Sorry About The Mess, Program Trap,
 *       Concussion Grenade, or by going missing.</li>
 *   <li>The sites, Battle Plan and Battle Order start on table, and nothing else: every character is deployed from
 *       hand.</li>
 *   <li>Ready-made decks.</li>
 *   <li>No insert in the first turn of the game, when the other player has had no chance to deploy anybody.</li>
 *   <li>Missing characters stay missing.</li>
 *   <li>R2-D2 and Artoo, who print two destiny numbers, always use the higher one.</li>
 *   <li>Both totals are shown, and the odds that an insert in a deck comes up with the next cards off its top; never
 *       its place.</li>
 * </ul>
 * <p>You win when the other player's Life Force is gone. The Dark Side goes first.</p>
 */
public class OddsTable {
    /** There is one length of game. */
    public static final int GAME = 1;
    public static final int STARTING_HAND = 8;
    public static final int SITES = 3;
    public static final int MIDDLE = 1;
    /** What a Force drain costs while Battle Plan or Battle Order is on table. */
    public static final int DRAIN_TAX = 3;
    public static final int MOVE_PRICE = 1;
    /**
     * A safety net only, far beyond a game's usual length: a game nobody has won after this many turns, of both players
     * together, goes to the player with more Life Force.
     */
    public static final int MOST_TURNS = 40;

    /** Endor: Dense Forest, Endor: Back Door (both in the Light deck) and Endor: Ancient Forest (in the Dark deck). */
    public static final String[] SITE_CARDS = {"8_72", "8_69", "8_158"};
    public static final String[] SITE_NAMES = {"Dense Forest", "Back Door", "Ancient Forest"};
    /** The Force icons of each site as printed: Light Side, Dark Side. */
    public static final int[][] ICONS = {{2, 1}, {2, 2}, {1, 2}};

    /** A Timer Mine on table: whose it is, where, and the turn it was deployed in. */
    public record Mine(PhysicalCard card, OddsSide owner, int site, int turn) {
    }

    private final List<OddsSide> _sides;
    private final List<OddsEvent> _events = new CopyOnWriteArrayList<>();
    private final Map<String, List<OddsOption>> _options = new ConcurrentHashMap<>();
    private final Map<String, String> _asks = new ConcurrentHashMap<>();
    private final PhysicalCard[] _sites = new PhysicalCard[SITES];
    private final Set<Integer> _drained = ConcurrentHashMap.newKeySet();
    private final List<Mine> _mines = new CopyOnWriteArrayList<>();
    private final Map<String, Integer> _lost = new ConcurrentHashMap<>();
    private volatile String _phase = "start";
    private volatile int _turn;
    private volatile OddsSide _active;
    private volatile String _winner;
    private volatile String _summary;
    private volatile String _cause;
    private volatile boolean _tutorial;
    private volatile Stakes _stakes;
    private volatile int _mostTurns = MOST_TURNS;

    public OddsTable(OddsSide first, OddsSide second) {
        if (first.getSide() == second.getSide())
            throw new IllegalArgumentException("Never Tell Me The Odds needs a Light and a Dark player");
        _sides = List.of(first, second);
    }

    public List<OddsSide> getSides() {
        return _sides;
    }

    /** The player in this seat, or null for somebody who only watches. */
    public OddsSide getSide(String seat) {
        for (OddsSide side : _sides)
            if (side.getSeat().equals(seat))
                return side;
        return null;
    }

    public OddsSide getOther(OddsSide side) {
        return _sides.get(0) == side ? _sides.get(1) : _sides.get(0);
    }

    public OddsSide getSide(Side side) {
        return _sides.get(0).getSide() == side ? _sides.get(0) : _sides.get(1);
    }

    public Stakes getStakes() {
        return _stakes;
    }

    public void setStakes(Stakes stakes) {
        _stakes = stakes;
    }

    /** A first game: prepared cards, and the page explains each step. */
    public boolean isTutorial() {
        return _tutorial;
    }

    public void setTutorial(boolean tutorial) {
        _tutorial = tutorial;
    }

    /** "start", "activate", "control", "deploy", "move", "draw" or "finished". */
    public String getPhase() {
        return _phase;
    }

    public void setPhase(String phase) {
        _phase = phase;
    }

    /** The turn after which the game goes to the player with more Life Force. */
    public int getMostTurns() {
        return _mostTurns;
    }

    public void setMostTurns(int mostTurns) {
        _mostTurns = mostTurns;
    }

    /** The turns of both players together, from 1. */
    public int getTurn() {
        return _turn;
    }

    /** Whose turn it is. */
    public OddsSide getActive() {
        return _active;
    }

    public void nextTurn(OddsSide active) {
        _turn++;
        _active = active;
        _drained.clear();
    }

    public PhysicalCard getSite(int site) {
        return _sites[site];
    }

    public void setSite(int site, PhysicalCard card) {
        _sites[site] = card;
    }

    /** The Force icons of a side at a site. */
    public static int icons(Side side, int site) {
        return ICONS[site][side == Side.LIGHT ? 0 : 1];
    }

    /** What a player may activate in a turn: 1, and the Force icons on their side of each site. */
    public int getForceGeneration(OddsSide side) {
        int force = 1;
        for (int site = 0; site < SITES; site++)
            force += icons(side.getSide(), site);
        return force;
    }

    /** What a Force drain by this player at a site makes the other player lose: the other player's Force icons there. */
    public int getDrain(OddsSide side, int site) {
        return icons(getOther(side).getSide(), site);
    }

    /** Control: presence there, and none of the other player. */
    public boolean controls(OddsSide side, int site) {
        return side.hasPresence(site) && !getOther(side).hasPresence(site);
    }

    /** The Timer Mines on table. */
    public List<Mine> getMines() {
        return _mines;
    }

    public boolean isPlanOnTable() {
        return _sides.get(0).getPlan() != null || _sides.get(1).getPlan() != null;
    }

    public int getDrainCost() {
        return isPlanOnTable() ? DRAIN_TAX : 0;
    }

    /** A site is drained once a turn. */
    public boolean hasDrained(int site) {
        return _drained.contains(site);
    }

    public void setDrained(int site) {
        _drained.add(site);
    }

    /** The active characters of both players at a site. */
    public List<OddsPiece> getCharactersAt(int site) {
        List<OddsPiece> here = new ArrayList<>();
        for (OddsSide side : _sides)
            here.addAll(side.getAt(site));
        return here;
    }

    public OddsPiece getPiece(int cardId) {
        for (OddsSide side : _sides) {
            OddsPiece piece = side.getPiece(cardId);
            if (piece != null)
                return piece;
        }
        return null;
    }

    /** What this player would lose if an insert came up now; 0 when their total is not the lower one. */
    public int getAtStake(OddsSide side) {
        return Math.max(0, getOther(side).getTotal() - side.getTotal());
    }

    /**
     * How near the top of this player's Reserve Deck the other player's insert is: -1 without one, else the number of
     * cards above it. Not for the players: they are told the odds only.
     */
    public static int depth(GameState gameState, String seat) {
        List<PhysicalCard> reserve = gameState.getReserveDeck(seat, false);
        for (int i = 0; i < reserve.size(); i++)
            if (reserve.get(i).isInserted())
                return i;
        return -1;
    }

    /**
     * What everybody can work out about the insert in this player's Reserve Deck: 0 without one, else the number of
     * places it may be in. It is never the top card, and is equally likely to be in each place under it, so the chance
     * that it comes up while this many cards leave the top is that many out of the places.
     */
    public static int places(GameState gameState, String seat) {
        List<PhysicalCard> reserve = gameState.getReserveDeck(seat, false);
        for (PhysicalCard card : reserve)
            if (card.isInserted())
                return reserve.size() - 1;
        return 0;
    }

    /** The chance, in percent, that the insert in this player's deck comes up while this many cards leave its top. */
    public static int chance(GameState gameState, String seat, int cards) {
        int places = places(gameState, seat);
        return places <= 0 || cards <= 0 ? 0 : Math.min(100, Math.round(100f * cards / places));
    }

    /** The winner's seat, or null while the game is on. */
    public String getWinner() {
        return _winner;
    }

    public String getSummary() {
        return _summary;
    }

    /** What decided the game: "drain", "insert", "time" or "empty". */
    public String getCause() {
        return _cause;
    }

    public void finished(String winner, String summary, String cause) {
        _winner = winner;
        _summary = summary;
        _cause = cause;
        _phase = "finished";
    }

    /** Counts Force lost: by seat and cause ("drain" or "insert"). */
    public void countLost(String seat, String cause, int amount) {
        _lost.merge(seat + ":" + cause, amount, Integer::sum);
    }

    public int getLost(String seat, String cause) {
        return _lost.getOrDefault(seat + ":" + cause, 0);
    }

    public List<OddsEvent> getEvents() {
        return new ArrayList<>(_events);
    }

    /** Notes something that happened; the caller adds the details. */
    public OddsEvent event(SwccgGame game, String type, OddsSide side) {
        Map<String, Integer> life = new LinkedHashMap<>();
        Map<String, Integer> force = new LinkedHashMap<>();
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (OddsSide each : _sides) {
            life.put(each.getSeat(), game.getGameState().getPlayerLifeForce(each.getSeat()));
            force.put(each.getSeat(), game.getGameState().getForcePile(each.getSeat()).size());
            totals.put(each.getSeat(), each.getTotal());
        }
        OddsEvent event = new OddsEvent(_events.size() + 1, _turn, type, side != null ? side.getSeat() : null, life, force, totals);
        _events.add(event);
        return event;
    }

    /** What the player asked now may choose, in the order of the answers; null when nothing is asked. */
    public List<OddsOption> getOptions(String seat) {
        return _options.get(seat);
    }

    /** What the question is about: "activate", "turn", "before", "cancel", "missing", "lose" or "pay". */
    public String getAsk(String seat) {
        return _asks.get(seat);
    }

    public void setOptions(String seat, String ask, List<OddsOption> options) {
        if (options == null) {
            _options.remove(seat);
            _asks.remove(seat);
        } else {
            _asks.put(seat, ask);
            _options.put(seat, List.copyOf(options));
        }
    }

    @Override
    public String toString() {
        return "Never Tell Me The Odds, " + _sides.get(0).getName() + " against " + _sides.get(1).getName();
    }
}
