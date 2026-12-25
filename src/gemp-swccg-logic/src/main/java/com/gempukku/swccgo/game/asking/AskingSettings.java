package com.gempukku.swccgo.game.asking;

import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.common.Phase;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * When the game asks one player: their passes given in advance (docs/passing.md), and what was passed because of them.
 * The rules do not change; {@link AskingRule} decides, and the pass is an ordinary answer. May be read and changed on any
 * thread, also while an answer is being worked out: a change counts from the next question on.
 * <p>
 * Not part of a snapshot or of the move log. {@link #toText} is for the header of a save.
 */
public final class AskingSettings {
    public enum Preset {
        /** Every time, as always. */
        EVERY_TIME,
        /** On other players' turns only what concerns this player. */
        CONCERNS_ME,
        /** On other players' turns only what is done to this player; on their own not for Defensive Shields alone. */
        QUICK
    }

    public enum Until { NONE, TURN, PHASE }

    public enum Mark { ALWAYS, NEVER }

    /** A card that could have been used. */
    public record Option(String blueprintId, int cardId, String title, String action) {
    }

    /**
     * A pass a setting made.
     * @param number counts from 1 in this game
     * @param what the question
     */
    public record Passed(int number, String what, List<Option> could) {
    }

    /** Where the game is, for "until". */
    public record Moment(String turnOf, Phase phase, int turn, int ownTurn) {
    }

    private static final int KEPT = 50;

    private volatile Preset _preset = Preset.EVERY_TIME;
    private volatile boolean _teammatesPassed = true;
    private final Map<String, Mark> _marks = new ConcurrentHashMap<>();
    private volatile Runnable _listener;
    private volatile Moment _now = new Moment(null, null, 0, 0);

    // Guarded by this
    private Until _until = Until.NONE;
    private Moment _untilSince;
    private boolean _next;
    private int _passedCount;
    private final Deque<Passed> _passed = new ArrayDeque<>();

    // Only the thread that plays the game
    private Moment _askedInPhase;
    private final Map<String, Object> _declinedIn = new HashMap<>();
    private final Map<String, Set<Integer>> _cardsHeld = new HashMap<>();
    private final Map<String, Set<String>> _optionsSeen = new HashMap<>();

    /** Called, on the thread that plays the game, when a setting passed or "until" or "next" ended by itself. */
    public void setListener(Runnable listener) {
        _listener = listener;
    }

    public Preset getPreset() {
        return _preset;
    }

    public void setPreset(Preset preset) {
        _preset = preset;
    }

    /** Whether a teammate's actions are passed that do not concern this player; does nothing with "every time". */
    public boolean isTeammatesPassed() {
        return _teammatesPassed;
    }

    public void setTeammatesPassed(boolean teammatesPassed) {
        _teammatesPassed = teammatesPassed;
    }

    /** By blueprint id. */
    public Map<String, Mark> getMarks() {
        return new TreeMap<>(_marks);
    }

    /**
     * Every printing of a card counts as the same card, foil or not.
     * @param mark null takes the mark away
     */
    public void setMark(String printing, Mark mark) {
        String blueprintId = BlueprintModifiers.strip(printing);
        if (mark == null)
            _marks.remove(blueprintId);
        else
            _marks.put(blueprintId, mark);
    }

    Mark getMark(String blueprintId) {
        return blueprintId == null ? null : _marks.get(BlueprintModifiers.strip(blueprintId));
    }

    public synchronized Until getUntil() {
        return _until;
    }

    /** "Pass until my next turn" and "Pass for this phase", from now on. */
    public synchronized void setUntil(Until until) {
        _until = until;
        _untilSince = until == Until.NONE ? null : _now;
    }

    public synchronized boolean isNext() {
        return _next;
    }

    /** "Ask me next": the next chance is asked, whatever else is set. */
    public synchronized void setNext(boolean next) {
        _next = next;
    }

    /** How many times a setting passed in this game. */
    public synchronized int getPassedCount() {
        return _passedCount;
    }

    /** The latest passes, newest first. */
    public synchronized List<Passed> getPassed() {
        return new ArrayList<>(_passed);
    }

    /** Whether nothing is set that could pass anything. */
    public synchronized boolean isAskedEveryTime() {
        return _preset == Preset.EVERY_TIME && _until == Until.NONE && !_marks.containsValue(Mark.NEVER);
    }

    /** Tells where the game is. A pass in advance whose time is over ends here. */
    void setNow(Moment now) {
        boolean ended;
        synchronized (this) {
            _now = now;
            ended = switch (_until) {
                case NONE -> false;
                case TURN -> _untilSince.ownTurn() != now.ownTurn();
                case PHASE -> !_untilSince.equals(now);
            };
            if (ended)
                setUntil(Until.NONE);
        }
        if (ended)
            changed();
    }

    /** The player is asked something they could act on. */
    void asked(boolean endsUntil) {
        boolean changed;
        synchronized (this) {
            changed = _next || endsUntil && _until != Until.NONE;
            _next = false;
            if (endsUntil)
                setUntil(Until.NONE);
        }
        if (changed)
            changed();
    }

    void passed(String what, List<Option> could) {
        synchronized (this) {
            _passed.addFirst(new Passed(++_passedCount, what, List.copyOf(could)));
            if (_passed.size() > KEPT)
                _passed.removeLast();
        }
        changed();
    }

    /** Whether this is the first time in this phase; for "one question for a whole phase". */
    boolean isFirstInPhase() {
        boolean first = !_now.equals(_askedInPhase);
        _askedInPhase = _now;
        return first;
    }

    /** Whether the player was asked about this option in this window of time already, and passed. */
    boolean wasDeclined(String option, Object window) {
        return window.equals(_declinedIn.get(option));
    }

    void noteDeclined(String option, Object window) {
        _declinedIn.put(option, window);
    }

    /**
     * @param when the kind of moment, such as other players' deploy phases
     * @param cards the player's cards in hand and on table
     * @param options the options the player has
     * @return those the player never had before at such a moment, although they held the card at the last one
     */
    Set<String> noteOptions(String when, Set<Integer> cards, Set<String> options) {
        Set<Integer> held = _cardsHeld.put(when, cards);
        Set<String> seen = _optionsSeen.computeIfAbsent(when, any -> new HashSet<>());
        Set<String> isNew = new HashSet<>();
        for (String option : options)
            if (seen.add(option) && held != null && held.contains(Integer.valueOf(option.substring(0, option.indexOf('|')))))
                isNew.add(option);
        return isNew;
    }

    private void changed() {
        Runnable listener = _listener;
        if (listener != null)
            listener.run();
    }

    /** All settings, without what was passed. */
    public synchronized String toText() {
        StringBuilder text = new StringBuilder(_preset.name()).append('|').append(_teammatesPassed).append('|').append(_next).append('|').append(_until);
        if (_untilSince != null)
            text.append(',').append(_untilSince.phase() == null ? "" : _untilSince.phase().name()).append(',').append(_untilSince.turn())
                    .append(',').append(_untilSince.ownTurn()).append(',').append(_untilSince.turnOf() == null ? "" : _untilSince.turnOf());
        for (Map.Entry<String, Mark> mark : getMarks().entrySet())
            text.append('|').append(mark.getKey()).append('=').append(mark.getValue());
        return text.toString();
    }

    /** Takes over the settings of {@link #toText}. */
    public synchronized void fromText(String text) {
        String[] parts = text.split("\\|");
        _preset = Preset.valueOf(parts[0]);
        _teammatesPassed = Boolean.parseBoolean(parts[1]);
        _next = Boolean.parseBoolean(parts[2]);
        String[] until = parts[3].split(",", 5);
        _until = Until.valueOf(until[0]);
        _untilSince = until.length < 5 ? null : new Moment(until[4].isEmpty() ? null : until[4], until[1].isEmpty() ? null : Phase.valueOf(until[1]),
                Integer.parseInt(until[2]), Integer.parseInt(until[3]));
        _marks.clear();
        for (int i = 4; i < parts.length; i++) {
            int equals = parts[i].lastIndexOf('=');
            _marks.put(parts[i].substring(0, equals), Mark.valueOf(parts[i].substring(equals + 1)));
        }
    }
}
