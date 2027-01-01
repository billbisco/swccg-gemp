package com.gempukku.swccgo.logic.lightsaber;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.stakes.Stakes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Settings and state of a game played as Lightsaber Combat Dueling rather than a normal game of the card game.
 *
 * <p>Two characters fight; the first to win {@link #getTarget()} rounds wins the match. In each exchange one attacks: a
 * strike (two destiny against the defense value; a miss is answered by a strike back), lightsaber combat (the higher of
 * two totals of two destiny, for which combat cards may be used) or a duel (the same with power or ability added). Then
 * whoever is behind may press once, using Force to draw one more destiny (a 1 or 2 is a feint: it cancels their highest
 * destiny instead), and play cards, see {@link FightCard}. Before each exchange both may return cards from hand to
 * their Used Pile with Traffic Control or Reactor Terminal and activate Force from the top of their Reserve Deck. The decks are small
 * and shuffled only at the start: after each exchange the Used Pile goes under the Reserve Deck as it lies, so a duelist
 * who keeps track of the cards knows what comes, and activates (or presses) until the right one is on top. A tie, a miss or a canceled attack scores for nobody, and the other one attacks next.</p>
 */
public class LightsaberTable {
    public static final int FULL_MATCH = 3;
    public static final int QUICK_MATCH = 2;
    public static final int STARTING_CARDS = 4;
    public static final int STARTING_FORCE = 2;
    public static final int MOST_CARDS = 7;
    public static final int MOST_COMBAT_CARDS = 2;
    /** The most Force a duelist may activate before an exchange. */
    public static final int MOST_ACTIVATED = 3;
    /** The Force a strike takes; so does a duel. Lightsaber combat is free. */
    public static final int ATTACK_PRICE = 1;
    /** What a duelist adds in a duel for being the challenger. */
    public static final int CHALLENGE = 2;
    /** The Force it takes to press, and less in a duel. */
    public static final int PRESS_PRICE = 2;
    public static final int PRESS_PRICE_IN_DUEL = 1;
    /** How often a duelist may press in one fight. */
    public static final int MOST_PRESSES = 1;
    /** A destiny drawn by pressing whose printed number is this or less is a feint. */
    public static final int FEINT = 2;
    /** What a feint in a strike of one's own takes from the other's defense value. */
    public static final int FEINT_AGAINST_DEFENSE = 4;
    /** Sense works with a destiny of this or less. */
    public static final int SENSE_DESTINY = 3;
    /** At the start of an exchange a hand is drawn up to this, or by one card. */
    public static final int HAND = 4;
    public static final String TRAFFIC_CONTROL = "1_66";
    public static final String REACTOR_TERMINAL = "1_228";
    /** The cards on top of the Reserve Deck each sees before the first round: something to keep track of from the start. */
    public static final int SEEN_AT_THE_START = 8;
    /** Cards that stay in the Reserve Deck when activating. */
    public static final int LEFT_IN_RESERVE = 3;

    private final List<Duelist> _duelists;
    private final int _target;
    private final int _siteCount;
    private final LightsaberTableListener _listener;

    private final List<DuelEvent> _events = new CopyOnWriteArrayList<>();
    private final Map<String, List<DuelOption>> _options = new ConcurrentHashMap<>();
    private final Map<String, String> _asks = new ConcurrentHashMap<>();
    private volatile String _phase = "start";
    private volatile int _round;
    private volatile int _exchange;
    private volatile int _site;
    private volatile Attack _attack;
    private volatile Duelist _attacker;
    private volatile int _need;
    private volatile boolean _strikeBack;
    private volatile int _less;
    private volatile boolean _bestOf3;
    private volatile boolean _lowerWins;
    private volatile boolean _thrown;
    private volatile String _winner;
    private volatile String _summary;
    private volatile Stakes _stakes;

    /**
     * @param first     a duelist (the human, at a table against the computer)
     * @param second    the other duelist
     * @param target    the rounds to win: {@link #FULL_MATCH} or {@link #QUICK_MATCH}
     * @param siteCount how many sites the match moves through
     * @param listener  comments on the match
     */
    public LightsaberTable(Duelist first, Duelist second, int target, int siteCount, LightsaberTableListener listener) {
        _duelists = List.of(first, second);
        _target = target;
        _siteCount = Math.max(1, siteCount);
        _listener = listener != null ? listener : new LightsaberTableListener() {
        };
    }

    public List<Duelist> getDuelists() {
        return _duelists;
    }

    /** The duelist in this seat, or null for somebody who only watches. */
    public Duelist getDuelist(String seat) {
        for (Duelist duelist : _duelists)
            if (duelist.getSeat().equals(seat))
                return duelist;
        return null;
    }

    public Duelist getOther(Duelist duelist) {
        return _duelists.get(0) == duelist ? _duelists.get(1) : _duelists.get(0);
    }

    /**
     * Whether whoever sits in this seat, or only watches, knows this card of the duelist's deck: their own once they have
     * seen it, the other's once everybody has or they looked at it.
     */
    public boolean isKnownTo(String seat, Duelist duelist, PhysicalCard card) {
        if (duelist.getSeat().equals(seat))
            return duelist.isKnown(card, false);
        return getDuelist(seat) != null ? duelist.isKnownToOther(card) : duelist.isKnown(card, true);
    }

    public int getTarget() {
        return _target;
    }

    public LightsaberTableListener getListener() {
        return _listener;
    }

    /** What the player has bet on the match; null when it is for fun. */
    public Stakes getStakes() {
        return _stakes;
    }

    public void setStakes(Stakes stakes) {
        _stakes = stakes;
    }

    /** "start", "ready", "scheme", "attack", "answer", "draw", "clash" or "finished". */
    public String getPhase() {
        return _phase;
    }

    public void setPhase(String phase) {
        _phase = phase;
    }

    public int getRound() {
        return _round;
    }

    /** The next round, at the next site. */
    public void nextRound() {
        _round++;
        _site = (_round - 1) % _siteCount;
    }

    public int getExchange() {
        return _exchange;
    }

    /** The next exchange: nobody has attacked yet. */
    public void nextExchange() {
        _exchange++;
        clearAttack();
    }

    public void clearAttack() {
        _attack = null;
        _attacker = null;
        _need = 0;
        _strikeBack = false;
        _less = 0;
        _bestOf3 = false;
        _lowerWins = false;
        _thrown = false;
        for (Duelist duelist : _duelists)
            duelist.clearExchange();
    }

    /** Which of the sites the match is at, from 0. */
    public int getSite() {
        return _site;
    }

    /** The attack of this exchange, or null before it. */
    public Attack getAttack() {
        return _attack;
    }

    public Duelist getAttacker() {
        return _attacker;
    }

    public void setAttack(Attack attack, Duelist attacker) {
        _attacker = attacker;
        _need = getOther(attacker).getDefense();
        _attack = attack;
    }

    /** Whether this strike answers one that missed. */
    public boolean isStrikeBack() {
        return _strikeBack;
    }

    public void setStrikeBack(boolean strikeBack) {
        _strikeBack = strikeBack;
    }

    /** What is subtracted from each destiny of the attacker. */
    public int getLess() {
        return _less;
    }

    public void setLess(int less) {
        _less = less;
    }

    /** Whether the defender draws 3 destiny and uses the best 2. */
    public boolean isBestOf3() {
        return _bestOf3;
    }

    public void setBestOf3() {
        _bestOf3 = true;
    }

    /** Whether the lower total wins this lightsaber combat. What a duelist draws by pressing is then subtracted. */
    public boolean isLowerWins() {
        return _lowerWins;
    }

    public void setLowerWins() {
        _lowerWins = true;
    }

    /** Whether the attacker has thrown the lightsaber in this duel. */
    public void setThrown() {
        _thrown = true;
    }

    /** What a destiny with this number counts for in the duelist's total in this fight. */
    public float getValue(Duelist duelist, float number) {
        float value = number;
        if (duelist == _attacker) {
            value -= _less;
            if (_attack == Attack.STRIKE)
                value += duelist.getStrikeBonus();
            else if (_attack == Attack.DUEL && _thrown)
                value++;
        }
        return Math.max(0, value);
    }

    /** Whether what this duelist draws by pressing is subtracted: from a strike against them, or from their own total when the lower one wins. */
    public boolean isPressSubtracted(Duelist duelist) {
        return _lowerWins || _attack == Attack.STRIKE && duelist != _attacker;
    }

    /** What a destiny with this printed number drawn by pressing counts for, if it is no feint. */
    public float getPressValue(Duelist duelist, float printed) {
        // The Emperor's will is stronger than his arm
        float number = printed + ("emperor".equals(duelist.getId()) ? 1 : 0);
        return isPressSubtracted(duelist) ? number : getValue(duelist, number);
    }

    /** The destiny a feint of this duelist cancels: the other's highest; their own highest when the lower total wins. Null in a strike of their own. */
    public Duelist.Destiny getFeinted(Duelist duelist) {
        return (_lowerWins ? duelist : getOther(duelist)).getDestiny(true);
    }

    /** What a feint of this duelist is worth now; 0 when there is nothing to cancel. */
    public float getFeintValue(Duelist duelist) {
        if (_attack == Attack.STRIKE && duelist == _attacker)
            return Math.min(FEINT_AGAINST_DEFENSE, _need);
        Duelist.Destiny destiny = getFeinted(duelist);
        return destiny != null ? destiny.getValue() : 0;
    }

    /** Whether a card with this printed number, drawn by pressing, is a feint: it is low enough, and does no less than adding it would. */
    public boolean isFeint(Duelist duelist, float printed) {
        float feint = getFeintValue(duelist);
        return printed <= FEINT && feint > 0 && feint >= getPressValue(duelist, printed);
    }

    /** By how much a card with this printed number brings the duelist forward when drawn by pressing. */
    public float getPressWorth(Duelist duelist, float printed) {
        return isFeint(duelist, printed) ? getFeintValue(duelist) : getPressValue(duelist, printed);
    }

    /** The Force it takes to press in this fight. */
    public int getPressPrice() {
        return _attack == Attack.DUEL ? PRESS_PRICE_IN_DUEL : PRESS_PRICE;
    }

    /** Whether this duelist may press once more in this fight, given this much Force. */
    public boolean canPress(Duelist duelist, int force) {
        return duelist.getPresses() < MOST_PRESSES && force >= getPressPrice();
    }

    /** The defense value a strike must beat. */
    public int getNeed() {
        return _need;
    }

    public void setNeed(int need) {
        _need = Math.max(0, need);
    }

    /** Who would win if the attack ended now; null for a tie, or before the destinies. */
    public Duelist getLeader() {
        Duelist attacker = _attacker;
        if (_attack == null || attacker == null || attacker.getTotal() == null)
            return null;
        Duelist defender = getOther(attacker);
        if (_attack == Attack.STRIKE)
            return attacker.getTotal() > _need ? attacker : defender;
        if (defender.getTotal() == null)
            return null;
        int compared = Float.compare(attacker.getTotal(), defender.getTotal());
        if (_lowerWins)
            compared = -compared;
        return compared > 0 ? attacker : compared < 0 ? defender : null;
    }

    /** The winner's seat, or null while the match is on. */
    public String getWinner() {
        return _winner;
    }

    public String getSummary() {
        return _summary;
    }

    public void finished(String winner, String summary) {
        _winner = winner;
        _summary = summary;
        _phase = "finished";
    }

    public List<DuelEvent> getEvents() {
        return new ArrayList<>(_events);
    }

    /** Notes something that happened; the caller adds the details. */
    public DuelEvent event(SwccgGame game, String type, Duelist duelist) {
        Map<String, Float> totals = new LinkedHashMap<>();
        Map<String, Integer> force = new LinkedHashMap<>();
        Map<String, Integer> rounds = new LinkedHashMap<>();
        for (Duelist each : _duelists) {
            totals.put(each.getSeat(), each.getTotal());
            force.put(each.getSeat(), game.getGameState().getForcePile(each.getSeat()).size());
            rounds.put(each.getSeat(), each.getRounds());
        }
        DuelEvent event = new DuelEvent(_events.size() + 1, _round, _exchange, type, duelist != null ? duelist.getSeat() : null, totals, force, rounds);
        _events.add(event);
        return event;
    }

    /** A duelist says something: a speech bubble on the page and a line in the game log. */
    public void say(SwccgGame game, String seat, String text, String mood) {
        Duelist duelist = getDuelist(seat);
        if (duelist == null || text == null)
            return;
        event(game, "say", duelist).text(text).with("mood", mood != null ? mood : "neutral");
        game.getGameState().sendMessage(duelist.getName() + ": " + text);
    }

    /** What the player asked now may choose, in the order of the answers; null when nothing is asked. */
    public List<DuelOption> getOptions(String seat) {
        return _options.get(seat);
    }

    /** What the question is about: "activate", "combatCard", "scheme", "attack", "answer", "draws", "clash", "pick" or "cancel". */
    public String getAsk(String seat) {
        return _asks.get(seat);
    }

    public void setOptions(String seat, String ask, List<DuelOption> options) {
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
        return "Lightsaber match " + _duelists.get(0).getName() + " against " + _duelists.get(1).getName() + ", first to " + _target;
    }
}
