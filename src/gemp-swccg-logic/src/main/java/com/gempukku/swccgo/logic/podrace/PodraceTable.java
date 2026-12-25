package com.gempukku.swccgo.logic.podrace;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.stakes.Stakes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Settings and state of a game played as a single Podrace rather than a normal game of the card game.
 *
 * <p>Each racer brings a Podracer and a race deck. The Podracers race at Tatooine: Podrace Arena by the rule of Boonta
 * Eve Podrace: race destinies are drawn each leg and stacked on the Podracer, and the first race total that is over the
 * target and higher than the other one wins. The Podracers' own game text changes the race destinies as in a normal game.
 * Force is the fuel: racers start with a little, get one more each leg and pay the printed costs of the racing cards they
 * hold (see {@link PitCard}) and of a 'damaged' Podracer.</p>
 */
public class PodraceTable {
    /** Boonta Eve Podrace: a race total over this wins. */
    public static final int BOONTA_EVE = 24;
    /** The long race: twice as far. */
    public static final int LONG_RACE = 49;

    public static final int LAPS = 3;
    public static final int STARTING_FORCE = 3;
    public static final int STARTING_PIT_CARDS = 2;

    private final List<PodraceRacer> _racers;
    private final int _target;
    private final PodraceTableListener _listener;

    private final List<PodraceEvent> _events = new CopyOnWriteArrayList<>();
    private final Map<String, List<PodraceOption>> _options = new ConcurrentHashMap<>();
    private volatile String _phase = "grid";
    private volatile int _leg;
    private volatile String _winner;
    private volatile String _summary;
    private volatile Stakes _stakes;

    /**
     * @param first    a racer (the human, at a table against the computer)
     * @param second   the other racer
     * @param target   the race total to beat: {@link #BOONTA_EVE} or {@link #LONG_RACE}
     * @param listener comments on the race
     */
    public PodraceTable(PodraceRacer first, PodraceRacer second, int target, PodraceTableListener listener) {
        _racers = List.of(first, second);
        _target = target;
        _listener = listener != null ? listener : new PodraceTableListener() {
        };
    }

    public List<PodraceRacer> getRacers() {
        return _racers;
    }

    /** The racer in this seat, or null for somebody who only watches. */
    public PodraceRacer getRacer(String seat) {
        for (PodraceRacer racer : _racers)
            if (racer.getSeat().equals(seat))
                return racer;
        return null;
    }

    public PodraceRacer getOther(PodraceRacer racer) {
        return _racers.get(0) == racer ? _racers.get(1) : _racers.get(0);
    }

    public int getTarget() {
        return _target;
    }

    public PodraceTableListener getListener() {
        return _listener;
    }

    /** What the player has bet on the race; null when it is for fun. */
    public Stakes getStakes() {
        return _stakes;
    }

    public void setStakes(Stakes stakes) {
        _stakes = stakes;
    }

    /** "grid", "draw", "pit" or "finished". */
    public String getPhase() {
        return _phase;
    }

    public void setPhase(String phase) {
        _phase = phase;
    }

    /** The leg being raced, from 1; 0 on the starting grid. */
    public int getLeg() {
        return _leg;
    }

    public void setLeg(int leg) {
        _leg = leg;
    }

    /** The winner's seat, or null while the race is on. */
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

    /** Which lap a race total is on: 1, 2 or 3. */
    public int lapOf(float total) {
        return Math.max(1, Math.min(LAPS, 1 + (int) Math.floor(total * LAPS / (_target + 1))));
    }

    /** How far around the whole race a total is, from 0 to 1. */
    public float progressOf(float total) {
        return Math.max(0, Math.min(1, total / (_target + 1)));
    }

    public List<PodraceEvent> getEvents() {
        return new ArrayList<>(_events);
    }

    /** Notes something that happened; the caller adds the details. */
    public PodraceEvent event(SwccgGame game, String type, PodraceRacer racer) {
        Map<String, Float> totals = new LinkedHashMap<>();
        Map<String, Integer> force = new LinkedHashMap<>();
        for (PodraceRacer each : _racers) {
            totals.put(each.getSeat(), getTotal(game, each));
            force.put(each.getSeat(), game.getGameState().getForcePile(each.getSeat()).size());
        }
        PodraceEvent event = new PodraceEvent(_events.size() + 1, _leg, type, racer != null ? racer.getSeat() : null, totals, force);
        _events.add(event);
        return event;
    }

    /** A racer says something: a speech bubble on the race page and a line in the game log. */
    public void say(SwccgGame game, String seat, String text, String means, String mood) {
        PodraceRacer racer = getRacer(seat);
        if (racer == null || text == null)
            return;
        event(game, "say", racer).text(text).with("means", means).with("mood", mood != null ? mood : "neutral");
        game.getGameState().sendMessage(racer.getName() + ": " + text + (means != null && !means.isEmpty() ? " (" + means + ")" : ""));
    }

    /** The race total of a racer's Podracer. */
    public static float getTotal(SwccgGame game, PodraceRacer racer) {
        if (racer.getPodracer() == null)
            return 0;
        return game.getModifiersQuerying().getPodracerRaceTotal(game.getGameState(), racer.getPodracer());
    }

    /** The race destinies on a racer's Podracer, the first one drawn first. */
    public static List<PhysicalCard> getRaceDestinies(SwccgGame game, PodraceRacer racer) {
        List<PhysicalCard> destinies = new ArrayList<>();
        if (racer.getPodracer() != null)
            for (PhysicalCard card : game.getGameState().getStackedCards(racer.getPodracer()))
                if (racer.getSeat().equals(card.getRaceDestinyForPlayer()))
                    destinies.add(card);
        return destinies;
    }

    /** What the player asked now may choose, in the order of the answers; null when nothing is asked. */
    public List<PodraceOption> getOptions(String seat) {
        return _options.get(seat);
    }

    public void setOptions(String seat, List<PodraceOption> options) {
        if (options == null)
            _options.remove(seat);
        else
            _options.put(seat, List.copyOf(options));
    }

    @Override
    public String toString() {
        return "Podrace " + Arrays.toString(_racers.stream().map(PodraceRacer::getName).toArray()) + " over " + _target;
    }
}
