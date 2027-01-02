package com.gempukku.swccgo.logic.senatebattle;

import java.util.EnumSet;
import java.util.Collection;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.stakes.Stakes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Settings and state of a game played as a Senate Battle rather than a normal game of the card game.
 *
 * <p>Two delegations fight over a number of motions, one battle each, with politics in place of power. A motion is
 * a turn: both sides activate and draw, each side has a turn to deploy, play cards and lobby, and then the side that proposes
 * the motion initiates the battle: battle cards, battle destiny, attrition and battle damage. What a side does not satisfy by
 * forfeiting is added to its damage; after the last motion the side with less damage wins, or with the same damage the one
 * that won more motions.</p>
 *
 * <p>The cards do what is printed on them, as far as that means anything at the Galactic Senate, and both sides have their
 * Objective on table. Lobbying is the only rule that is on no card. Do not add other texts to the cards, and do not
 * retell what is printed on them: the page shows the cards.</p>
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
    public static final int LOBBY_COST = 2;
    /** The total ability it takes to draw battle destiny. */
    public static final int ABILITY_FOR_DESTINY = 4;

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
    private volatile BattleDestiny _drawn;
    private volatile String _winner;
    private volatile String _summary;
    private volatile Stakes _stakes;
    private volatile boolean _tutorial;
    /** What each Objective adds to the politics of Rebel and Imperial leaders of ability less than 4; both are on table. */
    public static final int OBJECTIVE_BONUS = 2;
    private static final Set<Politician> LEADERS = EnumSet.of(Politician.LEIA, Politician.MON_MOTHMA, Politician.TARKIN, Politician.MOTTI);
    /** Who has politics but is no senator, and who is no senator at all. */
    private static final Set<Politician> NO_SENATORS = EnumSet.of(Politician.AMIDALA, Politician.VALORUM, Politician.MAS_AMEDDA, Politician.SEI_TARIA, Politician.SIO_BIBBLE,
            Politician.TARKIN, Politician.MOTTI);
    private static final Set<Politician> MAJORITY = EnumSet.of(Politician.PALPATINE, Politician.TENDAU_BENDON, Politician.LIANA_MERIAN, Politician.LOTT_DOD,
            Politician.ORN_FREE_TAA, Politician.TOONBUCK_TOORA, Politician.EDCEL_BAR_GANE, Politician.YEB_YEB_ADEMTHORN);

    private final Map<String, Boolean> _flipped = new ConcurrentHashMap<>();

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

    /** A first game: a hand of senators to begin with, and the first side proposes the first motion. The page explains the rest. */
    public boolean isTutorial() {
        return _tutorial;
    }

    public void setTutorial(boolean tutorial) {
        _tutorial = tutorial;
    }

    /** "start", "motion", "turn", "rollcall", "battle", "destiny", "damage" or "finished". */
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

    public static int politicsOf(Politician politician) {
        return LEADERS.contains(politician) ? 2 * OBJECTIVE_BONUS : politician.getPolitics();
    }

    public static boolean needsMajority(Politician politician) {
        return MAJORITY.contains(politician);
    }

    public boolean canBeLobbied(Senator target) {
        return !target.isLeader() && !target.hasCrossed() && politicsOf(target.getPolitician()) > 0;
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

    /** What a senator's politics are now. */
    public int politics(Senator senator) {
        Delegation home = homeOf(senator);
        if (home == null || senator.isSilenced())
            return 0;
        int politics = politicsOf(senator.getPolitician()) + senator.getChange();
        if (!senator.hasCrossed()) {
            if (senator.is(Politician.AMIDALA))
                politics += (has(home, Politician.PALPATINE) ? 1 : 0) + (home.count(Tactic.HOVERCAM) > 0 ? 1 : 0);
            if (senator.is(Politician.PASSEL_ARGENTE))
                politics += countSenators(getOther(home));
        }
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
        Politician politician = senator.getPolitician();
        if (home == null)
            return politician.getForfeit();
        int forfeit = politician.getForfeit();
        if (home.count(Tactic.SECURITY_CONTROL) > 0 && politician.getAbility() < 4 && !LEADERS.contains(politician))
            forfeit += 2;
        return forfeit;
    }

    /** Those a side can forfeit: not the leader, and nobody who has crossed. */
    public List<Senator> getForfeitable(Delegation side) {
        List<Senator> senators = getLoyal(side);
        senators.removeIf(Senator::isLeader);
        return senators;
    }

    /** The Force a side activates when a motion begins, as things are. */
    public int activation(Delegation side) {
        int force = FORCE_EACH_MOTION;
        if (has(side, Politician.VALORUM))
            force += (has(side, Politician.MAS_AMEDDA) ? 1 : 0) + (has(side, Politician.SEI_TARIA) ? 1 : 0);
        if (has(side, Politician.SIO_BIBBLE) && has(side, Politician.AMIDALA))
            force += 2;
        if (hasMajority(side) && side.count(Tactic.HOVERCAM) > 0)
            force += 3;
        return force;
    }

    // ---- the battle

    public int battleDestinies(Delegation side) {
        int draws = (ability(side) >= ABILITY_FOR_DESTINY ? 1 : 0) + side.getAddedDestinies();
        return isLimited(side) ? Math.min(1, draws) : draws;
    }

    /** Whether a side may not draw more than one battle destiny. */
    public boolean isLimited(Delegation side) {
        return isActive(getOther(side), Politician.EDCEL_BAR_GANE);
    }

    /** Politics, battle destiny and what has been added. */
    public int total(Delegation side) {
        return politics(side) + side.getDestiny() + side.getBonus();
    }

    /** The attrition against a side, from what the other has drawn. */
    public int attritionAgainst(Delegation side) {
        Delegation other = getOther(side);
        int attrition = other.getDestiny();
        if (isActive(other, Politician.TOONBUCK_TOORA))
            for (Delegation each : getDelegations())
                for (Senator senator : each.getFloor())
                    attrition += senator.getPolitician().getAgendas().contains(Agenda.AMBITION) ? 1 : 0;
        return attrition;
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

    /** What the question is about: "turn", "battle", "drawn", "response", "forfeit", "pick" or "number". */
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

    // ---- the Objectives

    /** "12_88", or "12_88_BACK" when it is flipped. */
    public String getObjective(Delegation side) {
        return (side.getSide() == Side.LIGHT ? "12_88" : "12_179") + (isFlipped(side) ? "_BACK" : "");
    }

    public String getObjectiveTitle(Delegation side) {
        return side.getSide() == Side.LIGHT ? isFlipped(side) ? "Sanity And Compassion" : "Plead My Case To The Senate" : isFlipped(side) ? "I Will Make It Legal" : "My Lord, Is That Legal?";
    }

    public boolean isFlipped(Delegation side) {
        return Boolean.TRUE.equals(_flipped.get(side.getSeat()));
    }

    /** Turns the Objective of a side over if it is time for that. */
    public boolean flips(Delegation side) {
        boolean before = isFlipped(side);
        int senators = 0;
        boolean agenda = false;
        for (Senator senator : getSupporters(side))
            if (isSenator(senator.getPolitician())) {
                senators++;
                agenda |= senator.getPolitician().getAgendas().contains(side.getSide() == Side.LIGHT ? Agenda.PEACE : Agenda.BLOCKADE);
            }
        boolean now = before ? senators >= 2 : senators >= 3 || senators == 2 && agenda;
        _flipped.put(side.getSeat(), now);
        return now != before;
    }

    /** The senators who count for the Objective of a side. */
    public int countSenators(Delegation side) {
        int count = 0;
        for (Senator senator : getSupporters(side))
            count += isSenator(senator.getPolitician()) ? 1 : 0;
        return count;
    }

    public static boolean isSenator(Politician politician) {
        return !NO_SENATORS.contains(politician);
    }

    public static boolean isLeaderOfWar(Politician politician) {
        return LEADERS.contains(politician);
    }

    /** Whether Alter can cancel this Effect. */
    public static boolean canBeAltered(Tactic tactic) {
        return tactic != Tactic.SECURITY_CONTROL && tactic != Tactic.LEAVING;
    }

    /** Immune to attrition of less than this. */
    public int immunity(Senator senator) {
        return Math.max(senator.getImmunity(), senator.is(Politician.AMIDALA) && !senator.isDiscredited() ? 3 : 0);
    }

    /** Whether two of them have an agenda in common. */
    public static boolean matches(Politician one, Politician two) {
        Collection<Agenda> agendas = two.getAgendas();
        return one.getAgendas().stream().anyMatch(agendas::contains);
    }
}
