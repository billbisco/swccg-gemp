package com.gempukku.swccgo.logic.senate;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.stakes.Stakes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Settings and state of a game played as Senate Politics rather than a normal game of the card game.
 *
 * <p>Two delegations debate one motion after the other; the first to have {@link #getTarget()} motions go its way wins.
 * The side that lost the last motion proposes the next one, and what it carries becomes law and helps it from then on.
 * The sides take turns: call delegates to the floor, play cards, and let one delegate speak, each once a motion. Making
 * the case is worth the delegate's politics, 3 more when the motion is about the delegate's agenda. Thunder is worth
 * politics and a destiny, whatever the agenda, but the rancor rises by the destiny. An accusation silences one of theirs, unless the comeback is good.
 * Whoever drives the rancor up to the patience of the chamber causes an uproar and loses the motion on the spot. When both
 * have yielded, each side draws destiny for the roll call and the votes are counted; a tie defeats the motion.</p>
 */
public class SenateTable {
    public static final int FULL_MATCH = 3;
    public static final int QUICK_MATCH = 2;
    public static final int STARTING_CARDS = 4;
    public static final int STARTING_FORCE = 1;
    /** Before each motion. */
    public static final int FORCE_EACH_MOTION = 3;
    public static final int CARDS_EACH_MOTION = 2;
    public static final int MOST_CARDS = 8;
    /** Delegates on the floor, the leader included. */
    public static final int SEATS = 4;
    public static final int CHOICE_OF_MOTIONS = 3;
    public static final int AGENDA_BONUS = 3;
    public static final int CASE_RANCOR = 1;
    public static final int ACCUSATION_RANCOR = 2;
    /** An accusation must beat the politics of the accused and this. */
    public static final int THICK_SKIN = 2;
    /** The comeback that fits adds this to it. */
    public static final int COMEBACK = 4;
    /** The votes that change sides when a delegate is shamed. */
    public static final int SHAME = 3;
    /** The votes for a comeback that wins the chamber over. */
    public static final int LAUGHS = 2;
    /** The highest destiny with which Sense and Alter work. */
    public static final int SENSE = 4;

    private final List<Delegation> _delegations;
    private final int _target;
    private final SenateScript _script;

    private final List<SenateEvent> _events = new CopyOnWriteArrayList<>();
    private final Map<String, List<SenateOption>> _options = new ConcurrentHashMap<>();
    private final Map<String, String> _asks = new ConcurrentHashMap<>();
    private volatile String _phase = "start";
    private volatile int _number;
    private volatile Motion _motion;
    private volatile Delegation _proposer;
    private volatile Delegation _turn;
    private volatile int _rancor;
    private volatile int _yields;
    private volatile String _winner;
    private volatile String _summary;
    private volatile Stakes _stakes;

    /**
     * @param first  a delegation (the human's, at a table against the computer)
     * @param second the other one, of the other side of the Force
     * @param target the motions to win: {@link #FULL_MATCH} or {@link #QUICK_MATCH}
     * @param script what is said
     */
    public SenateTable(Delegation first, Delegation second, int target, SenateScript script) {
        _delegations = List.of(first, second);
        _target = target;
        _script = script != null ? script : new SenateScript() {
        };
    }

    public List<Delegation> getDelegations() {
        return _delegations;
    }

    /** The delegation in this seat, or null for somebody who only watches. */
    public Delegation getDelegation(String seat) {
        for (Delegation delegation : _delegations)
            if (delegation.getSeat().equals(seat))
                return delegation;
        return null;
    }

    public Delegation getOther(Delegation delegation) {
        return _delegations.get(0) == delegation ? _delegations.get(1) : _delegations.get(0);
    }

    public int getTarget() {
        return _target;
    }

    public SenateScript getScript() {
        return _script;
    }

    /** What the player has bet on the match; null when it is for fun. */
    public Stakes getStakes() {
        return _stakes;
    }

    public void setStakes(Stakes stakes) {
        _stakes = stakes;
    }

    /** "start", "propose", "debate", "speech", "vote" or "finished". */
    public String getPhase() {
        return _phase;
    }

    public void setPhase(String phase) {
        _phase = phase;
    }

    /** The number of the motion, from 1. */
    public int getNumber() {
        return _number;
    }

    /** The motion on the floor, or null while none is. */
    public Motion getMotion() {
        return _motion;
    }

    public Delegation getProposer() {
        return _proposer;
    }

    /** The next motion will be proposed by this side; everybody may speak again. */
    public void nextMotion(Delegation proposer) {
        _number++;
        _motion = null;
        _proposer = proposer;
        _turn = null;
        _rancor = 0;
        for (Delegation delegation : _delegations)
            delegation.newMotion();
    }

    public void setMotion(Motion motion) {
        _motion = motion;
    }

    /** Whose turn it is in the debate, or null. */
    public Delegation getTurn() {
        return _turn;
    }

    public void setTurn(Delegation turn) {
        _turn = turn;
    }

    /** How many turns running have been yielded; two end the debate. */
    public int getYields() {
        return _yields;
    }

    public void setYields(int yields) {
        _yields = yields;
    }

    public int getRancor() {
        return _rancor;
    }

    public void setRancor(int rancor) {
        _rancor = Math.max(0, rancor);
    }

    /** The rancor at which there is an uproar. */
    public int getPatience() {
        return _motion != null ? _motion.getPatience() : 0;
    }

    public boolean isRule(HouseRule rule) {
        return _motion != null && _motion.getRule() == rule;
    }

    /** What a delegate's politics are now. */
    public int politics(Delegation side, Delegate delegate) {
        int politics = delegate.getPolitician().getPolitics();
        Delegation other = getOther(side);
        switch (delegate.getPolitician().getPerk()) {
            case CROWD:
                politics += Math.max(0, other.getFloor().size() - 1);
                break;
            case AMBITIOUS:
                for (Delegate each : side.getFloor())
                    if (each != delegate && each.getPolitician().getAgendas().contains(Agenda.AMBITION))
                        politics++;
                break;
            case ADVISER_OF_AMIDALA:
                politics += side.hasOnFloor(Politician.AMIDALA) ? 2 : 0;
                break;
            case SECONDS_AKS_MOE:
                politics += side.hasOnFloor(Politician.AKS_MOE) ? 2 : 0;
                break;
            default:
                break;
        }
        if (delegate.getPolitician() == Politician.AMIDALA && side.hasOnFloor(Politician.PALPATINE))
            politics++;
        return politics;
    }

    public boolean isOnTopic(Delegate delegate) {
        return _motion != null && delegate.getPolitician().getAgendas().contains(_motion.getAgenda());
    }

    /** What a speech is worth before any destiny, in parts: politics, agenda and whatever else counts now. */
    public Map<String, Integer> speechParts(Delegation side, Delegate speaker, Tone tone, boolean discredited) {
        Map<String, Integer> parts = new LinkedHashMap<>();
        if (!discredited) {
            parts.put("Politics", politics(side, speaker));
            if (tone == Tone.CASE && isOnTopic(speaker))
                parts.put("Agenda", AGENDA_BONUS);
        }
        if (speaker.has(Perk.UNDERDOG) && side.getVotes() < getOther(side).getVotes())
            parts.put("Behind", 2);
        if (tone == Tone.THUNDER && speaker.has(Perk.ROARS))
            parts.put("Roar", 2);
        if (tone == Tone.THUNDER && isRule(HouseRule.TELEVISED))
            parts.put("Live on the HoloNet", 1);
        if (tone == Tone.CASE && side.count(Law.MORALE) > 0)
            parts.put("Law", side.count(Law.MORALE));
        if (tone == Tone.CASE && side.has(LeaderAbility.PATIENT))
            parts.put("Patience", 3);
        if (side.hasHovercam())
            parts.put("Hovercam", 1);
        if (side.getNextBonus() > 0)
            parts.put("Support", side.getNextBonus());
        else if (side.getNextBonus() < 0)
            parts.put("Delayed", side.getNextBonus());
        return parts;
    }

    public int speechValue(Delegation side, Delegate speaker, Tone tone) {
        int sum = 0;
        for (int part : speechParts(side, speaker, tone, false).values())
            sum += part;
        return Math.max(0, sum);
    }

    /** By how much making the case raises the rancor (less than 0: lowers it). */
    public int caseRancor(Delegation side, Delegate speaker) {
        int rancor = speaker.has(Perk.CALMING) ? -2 : side.has(LeaderAbility.PATIENT) || isRule(HouseRule.LULLED) ? 0 : CASE_RANCOR;
        return rancor + side.getNextRancor();
    }

    /** What an accusation adds to its destiny. */
    public int accusationStrength(Delegation side, Delegate accuser, Delegate accused) {
        return politics(side, accuser) + (accuser.has(Perk.SUSPICIOUS) ? 2 : 0) + (accused.has(Perk.MIRED) ? 2 : 0)
                + (side.has(LeaderAbility.WOOKIEE) ? 2 : 0) - (getOther(side).has(LeaderAbility.WOOKIEE) ? 2 : 0) + Math.max(-3, side.getNextBonus());
    }

    /** What an accusation must be more than, before the comeback. */
    public int accusationNeed(Delegation accusedSide, Delegate accused) {
        return politics(accusedSide, accused) + THICK_SKIN;
    }

    /** The Force a delegate takes to join. */
    public int costToJoin(Delegation side, Politician politician) {
        return Math.max(0, politician.getCost() - side.count(Law.EXPRESS));
    }

    /** What is added to the roll call. */
    public int rollCallBonus(Delegation side) {
        int bonus = 2 * side.count(Law.WHIPS) + (side.has(LeaderAbility.CHAIR) ? 1 : 0);
        for (Delegate delegate : side.getFloor())
            if (delegate.has(Perk.WHIP))
                bonus++;
        return bonus;
    }

    /** Who has more votes; null when there are as many. */
    public Delegation getLeader() {
        int first = _delegations.get(0).getVotes(), second = _delegations.get(1).getVotes();
        return first == second ? null : _delegations.get(first > second ? 0 : 1);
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

    public List<SenateEvent> getEvents() {
        return new ArrayList<>(_events);
    }

    /** Notes something that happened; the caller adds the details. */
    public SenateEvent event(SwccgGame game, String type, Delegation side) {
        Map<String, Integer> votes = new LinkedHashMap<>();
        Map<String, Integer> force = new LinkedHashMap<>();
        Map<String, Integer> wins = new LinkedHashMap<>();
        for (Delegation each : _delegations) {
            votes.put(each.getSeat(), each.getVotes());
            force.put(each.getSeat(), game.getGameState().getForcePile(each.getSeat()).size());
            wins.put(each.getSeat(), each.getWins());
        }
        SenateEvent event = new SenateEvent(_events.size() + 1, _number, type, side != null ? side.getSeat() : null, _rancor, votes, force, wins);
        _events.add(event);
        return event;
    }

    /** What the player asked now may choose, in the order of the answers; null when nothing is asked. */
    public List<SenateOption> getOptions(String seat) {
        return _options.get(seat);
    }

    /** What the question is about: "propose", "turn", "speech", "accused", "comeback", "drawn", "pick" or "cancel". */
    public String getAsk(String seat) {
        return _asks.get(seat);
    }

    public void setOptions(String seat, String ask, List<SenateOption> options) {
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
        return "Senate debate " + _delegations.get(0).getName() + " against " + _delegations.get(1).getName() + ", first to " + _target;
    }
}
