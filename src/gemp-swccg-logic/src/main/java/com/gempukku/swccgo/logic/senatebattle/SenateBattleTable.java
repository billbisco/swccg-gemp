package com.gempukku.swccgo.logic.senatebattle;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.stakes.Stakes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Settings and state of a game played as a Senate Battle rather than a normal game of the card game.
 *
 * <p>Two delegations fight over a number of motions, one battle each, with politics in place of power. Both sides activate
 * and draw, the proposer chooses to be for or against the motion, and each side has a turn to deploy, play cards, whip and
 * lobby. At the roll call the senators whose conscience is on the other side cross the floor. Then come battle cards, battle
 * destiny, attrition and battle damage. What a side does not satisfy by forfeiting is added to its damage; after the last
 * motion the side with less damage wins, or with the same damage the one that won more motions. A battle does {@link #MOST_DIFFERENCE} damage at most for the difference of the totals,
 * and the side that is behind activates and draws a little more, so that no game is over early.</p>
 */
public class SenateBattleTable {
    public static final int FULL_GAME = 4;
    public static final int QUICK_GAME = 2;
    /** A tie is broken by further motions, but not for ever. */
    public static final int MOST_MOTIONS = 8;
    public static final int STARTING_CARDS = 6;
    public static final int STARTING_FORCE = 2;
    /** Activating Force stops with this many cards in the Reserve Deck, so that there is something left to draw destiny from. */
    public static final int RESERVE_KEPT = 6;
    /** Before each motion. */
    public static final int FORCE_EACH_MOTION = 6;
    public static final int CARDS_EACH_MOTION = 2;
    public static final int MOST_CARDS = 9;
    /** Politicians of a side at the Senate, the leader included. */
    public static final int SEATS = 4;
    public static final int MESSAGE_BONUS = 2;
    public static final int WHIP_COST = 1;
    public static final int LOBBY_COST = 2;
    /** What a whip adds against lobbying. */
    public static final int WHIP_BONUS = 2;
    /** The total ability it takes to draw battle destiny. */
    public static final int ABILITY_FOR_DESTINY = 4;
    public static final int MOST_DESTINIES = 3;
    /** The number of every battle destiny when numbers are banned. */
    public static final int BANNED_NUMBER = 3;
    public static final int LEADERS_BONUS = 3;
    public static final int HIGH_STAKES = 3;
    /** The most battle damage the difference of the totals makes; what cards add comes on top. */
    public static final int MOST_DIFFERENCE = 10;
    /** The Force and the cards more for the side that has taken more damage. */
    public static final int SYMPATHY_FORCE = 2;
    public static final int SYMPATHY_CARDS = 1;

    private final List<Delegation> _delegations;
    private final int _target;
    private final List<Motion> _pool;
    private final SenateBattleScript _script;

    private final List<SenateBattleEvent> _events = new CopyOnWriteArrayList<>();
    private final Map<String, List<SenateBattleOption>> _options = new ConcurrentHashMap<>();
    private final Map<String, String> _asks = new ConcurrentHashMap<>();
    private volatile List<Motion> _agenda = List.of();
    private volatile String _phase = "start";
    private volatile int _number;
    private volatile Delegation _proposer;
    private volatile Delegation _turn;
    private volatile Delegation _recount;
    private volatile BattleDestiny _drawn;
    private volatile String _winner;
    private volatile String _summary;
    private volatile Stakes _stakes;
    private volatile boolean _tutorial;

    /**
     * @param first   a delegation (the human's, at a table against the computer)
     * @param second  the other one, of the other side of the Force
     * @param target  the motions in the game: {@link #FULL_GAME} or {@link #QUICK_GAME}
     * @param motions the motions the game draws from
     * @param script  what is said, or null
     */
    public SenateBattleTable(Delegation first, Delegation second, int target, List<Motion> motions, SenateBattleScript script) {
        if (motions.isEmpty())
            throw new IllegalArgumentException("There are no motions");
        _delegations = List.of(first, second);
        _target = target;
        _pool = List.copyOf(motions);
        _script = script != null ? script : new SenateBattleScript() {
        };
    }

    public List<Delegation> getDelegations() {
        return _delegations;
    }

    /** The delegation in this seat, or null. */
    public Delegation getDelegation(String seat) {
        for (Delegation delegation : _delegations)
            if (delegation.getSeat().equals(seat))
                return delegation;
        return null;
    }

    public Delegation getOther(Delegation delegation) {
        return _delegations.get(0) == delegation ? _delegations.get(1) : _delegations.get(0);
    }

    /** The motions in the game, unless it is tied after them. */
    public int getTarget() {
        return _target;
    }

    public List<Motion> getPool() {
        return _pool;
    }

    public SenateBattleScript getScript() {
        return _script;
    }

    /** What the player has bet on the game; null when it is for fun. */
    public Stakes getStakes() {
        return _stakes;
    }

    public void setStakes(Stakes stakes) {
        _stakes = stakes;
    }

    /** A first game: plain motions, a hand of senators to begin with, and the first side proposes the first motion. The page explains the rest. */
    public boolean isTutorial() {
        return _tutorial;
    }

    public void setTutorial(boolean tutorial) {
        _tutorial = tutorial;
    }

    /** "start", "position", "turn", "rollcall", "battle", "destiny", "damage" or "finished". */
    public String getPhase() {
        return _phase;
    }

    public void setPhase(String phase) {
        _phase = phase;
    }

    /** All motions in their order, with those that only come after a tie. Not for the players: they see two. */
    public List<Motion> getAgenda() {
        return _agenda;
    }

    public void setAgenda(List<Motion> agenda) {
        _agenda = List.copyOf(agenda);
    }

    /** The number of the motion, from 1; 0 before the first. */
    public int getNumber() {
        return _number;
    }

    /** The motion being debated, or null before the first. */
    public Motion getMotion() {
        return _number > 0 && _number <= _agenda.size() ? _agenda.get(_number - 1) : null;
    }

    /** The motion after this one, or null when this is the last as things are. */
    public Motion getNext() {
        return _number < _target && _number < _agenda.size() ? _agenda.get(_number) : null;
    }

    public Delegation getProposer() {
        return _proposer;
    }

    /** The next motion will be proposed by this side; everybody is home again. */
    public void nextMotion(Delegation proposer) {
        _number++;
        _proposer = proposer;
        _turn = null;
        _recount = null;
        _drawn = null;
        for (Delegation delegation : _delegations)
            delegation.newMotion();
    }

    /** Whose turn it is, or null. */
    public Delegation getTurn() {
        return _turn;
    }

    public void setTurn(Delegation turn) {
        _turn = turn;
    }

    /** The battle destiny that has just been drawn, or null. */
    public BattleDestiny getDrawn() {
        return _drawn;
    }

    public void setDrawn(BattleDestiny drawn) {
        _drawn = drawn;
    }

    /** The side that draws one more in a recount, or null. */
    public void setRecount(Delegation side) {
        _recount = side;
    }

    public boolean isTwist(Twist twist) {
        Motion motion = getMotion();
        return motion != null && motion.getTwist() == twist;
    }

    // ---- what a game by the printed rules has otherwise (PrintedSenateBattleTable)

    /** Whether the cards do what is printed on them, with lobbying as the only rule besides. */
    public boolean isPrinted() {
        return false;
    }

    public int politicsOf(Politician politician) {
        return politician.getPolitics();
    }

    public Set<Agenda> agendasOf(Politician politician) {
        return politician.getAgendas();
    }

    public boolean needsMajority(Politician politician) {
        return politician.needsMajority();
    }

    /** What a politician does here. */
    public String textOf(Politician politician) {
        return politician.getText();
    }

    /** What a card does here. */
    public String textOf(Tactic tactic, String blueprintId) {
        return tactic.getText();
    }

    public int forceFor(Tactic tactic) {
        return tactic.getForce();
    }

    public boolean stays(Tactic tactic) {
        return tactic.stays();
    }

    public boolean isFor(Tactic tactic, Tactic.When when) {
        return tactic.isFor(when);
    }

    public String whenFor(Tactic tactic) {
        return tactic.getWhen();
    }

    /** How many politicians a side can have at the Senate. */
    public int seats() {
        return SEATS;
    }

    /** The most battle damage for the difference of the totals. */
    public int mostDifference() {
        return MOST_DIFFERENCE;
    }

    public boolean canBeLobbied(Senator target) {
        return !target.isLeader() && !target.hasCrossed() && !target.is(Politician.LEIA);
    }

    // ---- the senators

    /** The side a senator belongs to, or null when no longer at the Senate. */
    public Delegation homeOf(Senator senator) {
        for (Delegation delegation : _delegations)
            if (delegation.getFloor().contains(senator))
                return delegation;
        return null;
    }

    /** Those who count for a side now: its own who have not crossed, and theirs who have. */
    public List<Senator> getSupporters(Delegation side) {
        List<Senator> supporters = new ArrayList<>();
        for (Senator senator : side.getFloor())
            if (!senator.hasCrossed())
                supporters.add(senator);
        for (Senator senator : getOther(side).getFloor())
            if (senator.hasCrossed())
                supporters.add(senator);
        return supporters;
    }

    /** The senators of a side who have not crossed the floor. */
    public List<Senator> getLoyal(Delegation side) {
        List<Senator> loyal = new ArrayList<>();
        for (Senator senator : side.getFloor())
            if (!senator.hasCrossed())
                loyal.add(senator);
        return loyal;
    }

    /** Where a politician of this side stands on the motion; plain while the position is open. */
    public Standing standing(Delegation side, Politician politician) {
        Motion motion = getMotion();
        return motion == null ? Standing.PLAIN : motion.standing(politician, side.getPosition());
    }

    /** Whether a senator will cross the floor at the roll call as things are. */
    public boolean isWavering(Delegation side, Senator senator) {
        return !senator.isLeader() && !senator.hasCrossed() && !senator.isWhipped() && standing(side, senator.getPolitician()) == Standing.TORN;
    }

    /** What a senator's politics are now. */
    public int politics(Senator senator) {
        Delegation home = homeOf(senator);
        if (home == null || senator.isSilenced())
            return 0;
        int politics = senator.getPolitician().getPolitics() + senator.getChange();
        if (!senator.hasCrossed()) {
            if (standing(home, senator.getPolitician()) == Standing.MESSAGE)
                politics += MESSAGE_BONUS;
            if (senator.is(Politician.AMIDALA) && has(home, Politician.PALPATINE))
                politics++;
            if (senator.is(Politician.PASSEL_ARGENTE))
                politics += Math.min(2, getLoyal(getOther(home)).size());
        }
        if (senator.isLeader() && isTwist(Twist.LEADERS_DEBATE))
            politics += LEADERS_BONUS;
        return Math.max(0, politics);
    }

    /** The total politics of a side at the Senate. */
    public int politics(Delegation side) {
        int sum = 0;
        for (Senator senator : getSupporters(side))
            sum += politics(senator);
        return sum;
    }

    /** The total ability of a side at the Senate. */
    public int ability(Delegation side) {
        int sum = 0;
        for (Senator senator : getSupporters(side))
            sum += senator.getPolitician().getAbility();
        return sum;
    }

    /** The highest ability among a side's own politicians: what Sense and Alter need. */
    public int bestAbility(Delegation side) {
        int best = 0;
        for (Senator senator : getLoyal(side))
            best = Math.max(best, senator.getPolitician().getAbility());
        return best;
    }

    public boolean hasMajority(Delegation side) {
        return politics(side) > politics(getOther(side));
    }

    /** Whether a politician is there for this side with a game text that is not canceled. */
    public boolean has(Delegation side, Politician politician) {
        Senator senator = side.find(politician);
        return senator != null && !senator.hasCrossed() && !senator.isDiscredited();
    }

    /** Whether what a politician can do for this side works now, majority included. */
    public boolean isActive(Delegation side, Politician politician) {
        return has(side, politician) && (!needsMajority(politician) || hasMajority(side));
    }

    /** Whether the game text of a senator works now. */
    public boolean isTextActive(Senator senator) {
        Delegation home = homeOf(senator);
        return home != null && isActive(home, senator.getPolitician());
    }

    /** As {@link #isActive}, for what works once a motion: the senator who can still do it, or null. */
    public Senator ready(Delegation side, Politician politician) {
        Senator senator = side.find(politician);
        return senator != null && !senator.isTextUsed() && isActive(side, politician) ? senator : null;
    }

    public int forfeit(Senator senator) {
        Delegation home = homeOf(senator);
        int forfeit = senator.getPolitician().getForfeit();
        if (home == null)
            return forfeit;
        if (senator.is(Politician.RUNE_HAAKO) && has(home, Politician.LOTT_DOD))
            forfeit += 2;
        return forfeit + 2 * home.count(Tactic.SECURITY_CONTROL);
    }

    /** Those a side can forfeit: not the leader, and nobody who has crossed. */
    public List<Senator> getForfeitable(Delegation side) {
        List<Senator> senators = getLoyal(side);
        senators.removeIf(Senator::isLeader);
        return senators;
    }

    /** Whether two politicians have a printed agenda in common. */
    public static boolean shareAgenda(Politician one, Politician two) {
        return !Collections.disjoint(one.getAgendas(), two.getAgendas());
    }

    // ---- what things cost, and how often

    /** What something other than deploying costs now. */
    public int cost(int force) {
        return force > 0 && isTwist(Twist.SPENDING_LIMIT) ? force + 1 : force;
    }

    public int lobbyCost() {
        return isTwist(Twist.OPEN_LOBBY) ? 0 : cost(LOBBY_COST);
    }

    public int getLobbiesLeft(Delegation side) {
        return Math.max(0, (isTwist(Twist.OPEN_LOBBY) ? 2 : 1) - side.getLobbies());
    }

    /** A lobby must draw a destiny higher than this. */
    public int lobbyNeed(Senator target) {
        return politics(target) + (target.isWhipped() ? WHIP_BONUS : 0);
    }

    /** What it costs to bribe a senator. */
    public int bribeCost(Senator target) {
        return cost(Math.max(1, politics(target)));
    }

    /** Whether a side has taken more damage than the other: the Senate has some sympathy for it. */
    public boolean isBehind(Delegation side) {
        return side.getDamage() > getOther(side).getDamage();
    }

    /** The Force a side activates when a motion begins, as things are. */
    public int activation(Delegation side) {
        int force = FORCE_EACH_MOTION - (isTwist(Twist.POWER_LOSS) ? 3 : 0);
        if (isActive(side, Politician.MAS_AMEDDA))
            force += has(side, Politician.VALORUM) ? 2 : 1;
        if (isActive(side, Politician.SIO_BIBBLE) && has(side, Politician.AMIDALA))
            force += 2;
        if (isActive(side, Politician.TIKKES))
            force += 2;
        if (hasMajority(side))
            force += 2 * side.count(Tactic.HOVERCAM);
        if (isBehind(side))
            force += SYMPATHY_FORCE;
        return force;
    }

    // ---- the battle

    /** How many battle destinies a side draws in all, as things are. */
    public int battleDestinies(Delegation side) {
        int draws = (ability(side) >= ABILITY_FOR_DESTINY ? 1 : 0) + side.getAddedDestinies() + (isTwist(Twist.PHOTO_FINISH) ? 1 : 0) + (_recount == side ? 1 : 0);
        return Math.min(isLimited(side) ? 1 : MOST_DESTINIES, draws);
    }

    /** Whether a side may not draw more than one battle destiny. */
    public boolean isLimited(Delegation side) {
        Delegation other = getOther(side);
        return isActive(other, Politician.HOROX_RYYDER) || isActive(other, Politician.EDCEL_BAR_GANE);
    }

    /** Politics, battle destiny and what has been added. */
    public int total(Delegation side) {
        return politics(side) + side.getDestiny() + side.getBonus();
    }

    /** The attrition against a side, from what the other has drawn. */
    public int attritionAgainst(Delegation side) {
        Delegation other = getOther(side);
        int attrition = other.getDestiny() * (isTwist(Twist.LANDSLIDE) ? 2 : 1);
        if (isActive(other, Politician.TOONBUCK_TOORA))
            for (Senator senator : getLoyal(other))
                if (senator.getPolitician().getAgendas().contains(Agenda.AMBITION))
                    attrition++;
        return Math.max(0, attrition - side.getShelter());
    }

    /** What is added to the battle damage if this side wins, by reason. */
    public Map<String, Integer> damageBonus(Delegation side) {
        Map<String, Integer> bonus = new LinkedHashMap<>();
        for (Politician politician : new Politician[]{Politician.SEI_TARIA, Politician.AKS_MOE})
            if (isActive(side, politician))
                bonus.put(politician.getName(), 1);
        if (side.getAddedDamage() > 0)
            bonus.put("Political Effect", side.getAddedDamage());
        if (isTwist(Twist.HIGH_STAKES))
            bonus.put(Twist.HIGH_STAKES.getName(), HIGH_STAKES);
        return bonus;
    }

    // ---- the end

    /** The winner's seat, or null while the game is on. */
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

    // ---- what the page shows

    public List<SenateBattleEvent> getEvents() {
        return new ArrayList<>(_events);
    }

    /** Notes something that happened; the caller adds the details. */
    public SenateBattleEvent event(SwccgGame game, String type, Delegation side) {
        Map<String, SideState> state = new LinkedHashMap<>();
        for (Delegation each : _delegations)
            state.put(each.getSeat(), new SideState(each.getDamage(), game.getGameState().getForcePile(each.getSeat()).size(), politics(each), ability(each), each.getDestiny(),
                    each.getAttrition(), each.getBattleDamage(), battleDestinies(each)));
        SenateBattleEvent event = new SenateBattleEvent(_events.size() + 1, _number, type, side != null ? side.getSeat() : null, state);
        _events.add(event);
        return event;
    }

    /** What the player asked now may choose, in the order of the answers; null when nothing is asked. */
    public List<SenateBattleOption> getOptions(String seat) {
        return _options.get(seat);
    }

    /** What the question is about: "position", "turn", "battle", "drawn", "response", "forfeit", "pick", "number" or "maintenance". */
    public String getAsk(String seat) {
        return _asks.get(seat);
    }

    public void setOptions(String seat, String ask, List<SenateBattleOption> options) {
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
        return "Senate Battle " + _delegations.get(0).getName() + " against " + _delegations.get(1).getName() + ", " + _target + " motions";
    }
}
