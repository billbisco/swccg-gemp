package com.gempukku.swccgo.freetable;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.polling.WaitingRequest;
import com.gempukku.swccgo.freetable.FreeThing.Card;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * A table without rules (#2017, docs/free-table.md): up to eight people lay their decks on it and move the cards themselves.
 *
 * <p>Every card is always in exactly one place: in a {@link FreeThing} on the table or in somebody's hand. Each step of a
 * player ({@link #act}) is done whole or not at all: what it changes is copied first ({@link #edit}), and the same copies
 * are what "take back" brings back.</p>
 *
 * <p>{@link #view} is all that a client ever hears. What its player may not see is not in it: a face-down card has a back
 * and no name, a pile has its top card and a number, a hand is a number. The ids in it belong to places and not to cards,
 * so a card that went through a pile or a hand can't be recognized.</p>
 */
public final class FreeTable {
    public static final int SEATS = 8;
    /** How wide the place of one player is, and how deep the table is from its middle to an edge. */
    static final double WIDE = 18, HALF = 6.35;
    /** What is held this long without a word from who holds it is let go. */
    static final long HOLD_MS = 8_000;
    /** A page that has not asked for this long is away: it asks at least every 25 seconds. */
    static final long AWAY_MS = 40_000;
    private static final int MOST_THINGS = 900, MOST_STEPS = 60, MOST_LINES = 200, MOST_CARDS = 320;
    private static final double PEEK = .32;

    /** Why something can't be done, in words for the player. */
    private static final class Refused extends RuntimeException {
        Refused(String why) {
            super(why, null, false, false);
        }
    }

    record Held(String key, Card card) {
    }

    /** Somebody looks through a pile: a key for each card that they see. */
    private record Look(String pile, boolean all, Map<Integer, String> keys) {
    }

    static final class Seat {
        final int number;
        String name;
        boolean dark, deck, starting;
        /** What the player wears (#2003): light, dark, mat and shelf, each the id of an item or "". Null without any. */
        JSONObject worn;
        List<Held> hand = new ArrayList<>();
        long handVersion, handStamp;
        // not kept
        long seen;
        boolean here;
        Look look;
        long lookVersion;
        JSONArray shown = new JSONArray();
        long shownVersion;
        final Set<String> done = new LinkedHashSet<>();

        Seat(int number, String name) {
            this.number = number;
            this.name = name;
        }
    }

    private record Line(long id, long version, int seat, String about, String text, long at) {
    }

    /** One step of a player that can be taken back. */
    private static final class Step {
        final int seat;
        final Map<String, FreeThing> things = new LinkedHashMap<>();
        final Map<Integer, List<Held>> hands = new LinkedHashMap<>();
        final Map<Integer, Long> handStamps = new HashMap<>();
        final Map<String, Long> after = new HashMap<>();
        int turn;
        String text = "a small move";

        Step(int seat, int turn) {
            this.seat = seat;
            this.turn = turn;
        }
    }

    private record Waiting(String viewer, long since, WaitingRequest request) {
    }

    private final String _code;
    private final CardKinds _kinds;
    private final Random _random;
    private final Seat[] _seats = new Seat[SEATS];
    private final Map<String, FreeThing> _things = new LinkedHashMap<>();
    /** Ids that are not there any more, and since when; only for clients that were here before that. */
    private final Map<String, Long> _gone = new LinkedHashMap<>();
    private final List<Line> _lines = new ArrayList<>();
    private final List<JSONObject> _events = new ArrayList<>();
    private final List<Step> _steps = new ArrayList<>();
    private final List<Waiting> _waiting = new ArrayList<>();
    private final Map<String, Long> _watchers = new LinkedHashMap<>();
    /** Another one after each start of the server: a client from before it gets everything anew. */
    private final String _epoch;
    private String _host;
    private boolean _open, _watch, _anybody = true, _game;
    private int _turn = -1;
    private double _x0 = -WIDE / 2, _x1 = WIDE / 2;
    private long _version = 1, _tableVersion = 1, _partsVersion = 1, _layer = 1, _stamp = 1, _line = 1, _goneBefore;
    private int _nextCard = 1;
    private long _lastPerson;
    private Step _step;
    /** Somebody asks another player to take back their step: who, whose, which. */
    private int _askFrom = -1, _askOf = -1;
    private Step _askStep;
    private Consumer<FreeTable> _keeper = table -> {
    };

    FreeTable(String code, String host, boolean open, CardKinds kinds, Random random, long now) {
        _code = code;
        _kinds = kinds;
        _random = random;
        _epoch = id("");
        _open = open;
        _host = host;
        _lastPerson = now;
        sit(host, now);
    }

    private String id(String start) {
        return start + Long.toString(_random.nextLong() & 0xffffffffffL, 36);
    }

    public String code() {
        return _code;
    }

    public synchronized String host() {
        return _host;
    }

    public synchronized boolean isOpen() {
        return _open;
    }

    public synchronized boolean watchersAllowed() {
        return _watch;
    }

    /** The names of those who have a seat. */
    public synchronized List<String> people() {
        List<String> names = new ArrayList<>();
        for (Seat seat : _seats)
            if (seat != null)
                names.add(seat.name);
        return names;
    }

    public synchronized boolean anybodyHere() {
        for (Seat seat : _seats)
            if (seat != null && seat.here)
                return true;
        return false;
    }

    public synchronized boolean hasRoom() {
        return people().size() < SEATS;
    }

    public synchronized long lastPerson() {
        return _lastPerson;
    }

    /** Told after each change that has to be kept. */
    synchronized void keepIn(Consumer<FreeTable> keeper) {
        _keeper = keeper;
    }

    // ---- coming and going

    private Seat seatOf(String name) {
        for (Seat seat : _seats)
            if (seat != null && seat.name.equals(name))
                return seat;
        return null;
    }

    public synchronized boolean hasSeat(String name) {
        return seatOf(name) != null;
    }

    /** Sits this person down, or finds their seat. False when the table is full. */
    public synchronized boolean sit(String name, long now) {
        Seat seat = seatOf(name);
        if (seat == null) {
            for (int i = 0; i < SEATS && seat == null; i++)
                if (_seats[i] == null)
                    seat = _seats[i] = new Seat(i, name);
            if (seat == null)
                return false;
            _watchers.remove(name);
            _x0 = Math.min(_x0, middle(seat.number) - WIDE / 2);
            _x1 = Math.max(_x1, middle(seat.number) + WIDE / 2);
            if (_host == null)
                _host = name;
            say(seat, "sits down.", now);
        }
        seat.seen = _lastPerson = now;
        seat.here = true;
        tableChanged();
        kept();
        return true;
    }

    /** What this player wears (#2003); for the eye only. "" is the usual one. */
    public synchronized void wears(String name, String light, String dark, String mat, String shelf) {
        Seat seat = seatOf(name);
        JSONObject look = null;
        if (!light.isEmpty() || !dark.isEmpty() || !mat.isEmpty() || !shelf.isEmpty()) {
            look = new JSONObject(true);
            look.put("light", light);
            look.put("dark", dark);
            look.put("mat", mat);
            if (!shelf.isEmpty())
                look.put("shelf", shelf);
        }
        if (seat == null || Objects.equals(look, seat.worn))
            return;
        seat.worn = look;
        tableChanged();
        kept();
    }

    /** Gets up for good: their cards leave the table with them, and what they held of others is laid down. */
    private void getUp(Seat seat, long now) {
        clear(seat);
        if (!seat.hand.isEmpty()) {
            FreeThing left = pile(seat.number, null, 0, 4);
            left.owner = -1;
            for (Held held : hand(seat))
                left.cards.add(held.card.up(false));
            seat.hand.clear();
        }
        for (FreeThing thing : new ArrayList<>(_things.values()))
            if (thing.owner == seat.number) {
                edit(thing).owner = -1;
                if (!thing.isCounter())
                    thing.kind = thing.name = null;
            }
        for (FreeThing thing : _things.values())
            if (thing.holder == seat.number)
                letGo(thing);
        _seats[seat.number] = null;
        _steps.clear(); // they would bring cards back that are not here any more
        _askStep = null;
        _askFrom = _askOf = -1;
        say(seat, "gets up and takes their cards along.", now);
        if (seat.name.equals(_host)) {
            _host = null;
            for (Seat other : _seats)
                if (other != null && (_host == null || other.here && !seatOf(_host).here))
                    _host = other.name;
        }
        if (_turn == seat.number)
            _turn = next(seat.number);
        tableChanged();
    }

    /** Nobody has a seat any more. */
    public synchronized boolean isEmpty() {
        return people().isEmpty();
    }

    /** A player is called something else now, or has closed their account. */
    synchronized void rename(String oldName, String newName) {
        Seat seat = seatOf(oldName);
        if (seat != null)
            seat.name = newName;
        if (oldName.equals(_host))
            _host = newName;
        for (int i = 0; i < _lines.size(); i++) {
            Line line = _lines.get(i);
            if (line.text.startsWith(oldName + " ") || line.text.contains(oldName))
                _lines.set(i, new Line(line.id, ++_version, line.seat, line.about, line.text.replace(oldName, newName), line.at));
        }
        tableChanged();
        kept();
    }

    // ---- where things are

    /** The middle of a seat's place: the first two sit across from each other, the next two beside them, and so on to both sides. */
    static double middle(int seat) {
        int column = seat / 2;
        return WIDE * (column % 2 == 1 ? (column + 1) / 2 : -column / 2);
    }

    static boolean far(int seat) {
        return seat % 2 == 1;
    }

    /** A point of a seat's place, as its player sees it, on the table. */
    private double[] at(int seat, double x, double z) {
        return new double[]{round(middle(seat) + (far(seat) ? -x : x)), round(far(seat) ? -z : z)};
    }

    private static int upright(int seat) {
        return far(seat) ? 180 : 0;
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    private static int degrees(int turn) {
        int way = Math.floorMod(turn, 360);
        return way > 180 ? way - 360 : way;
    }

    /** Whether this is read sideways now: a site with its front up. */
    private boolean wide(FreeThing thing) {
        Card top = thing.top();
        return thing.isCard() && top.up() && _kinds.of(top.blueprint()).wide();
    }

    private boolean free(double x, double z, double wide, double deep) {
        for (FreeThing thing : _things.values()) {
            boolean side = Math.floorMod(thing.turn, 180) != 0;
            if (Math.abs(thing.x - x) < (wide + (side ? 1.4 : 1)) / 2 && Math.abs(thing.z - z) < (deep + (side ? 1 : 1.4)) / 2)
                return false;
        }
        return true;
    }

    /** A free place for a card that is laid down without saying where. Locations go in a row in the middle. */
    private double[] room(Seat seat, Card card, boolean start) {
        if (_kinds.of(card.blueprint()).location())
            for (int i = 0; i < 40; i++) {
                double x = middle(seat.number) + 1.55 * (i % 2 == 1 ? (i + 1) / 2 : -i / 2);
                if (x > _x0 + 1 && x < _x1 - 1 && free(x, 0, 1.4, 1))
                    return new double[]{round(x), 0};
            }
        else {
            double[] rows = start ? new double[]{5.35, 3.85} : new double[]{1.75, 3.2, 4.65};
            for (double row : rows)
                for (int i = 0; i < 15; i++) {
                    double[] spot = at(seat.number, start ? -8.1 + 1.1 * i : 1.1 * (i % 2 == 1 ? (i + 1) / 2 : -i / 2), row);
                    if ((!start || i < 9) && free(spot[0], spot[1], .95, 1.35))
                        return spot;
                }
        }
        return at(seat.number, _random.nextInt(9) - 4, 3 + _random.nextInt(10) / 10.0);
    }

    private static double[] place(String kind) {
        return switch (kind) {
            case FreeThing.RESERVE -> new double[]{3.9, 5.35};
            case FreeThing.FORCE -> new double[]{5.3, 5.35};
            case FreeThing.USED -> new double[]{6.7, 5.35};
            case FreeThing.LOST -> new double[]{8.1, 5.35};
            case FreeThing.OUTSIDE -> new double[]{8.1, 3.75};
            default -> null;
        };
    }

    static String nameOf(String kind) {
        return switch (kind) {
            case FreeThing.RESERVE -> "Reserve Deck";
            case FreeThing.FORCE -> "Force Pile";
            case FreeThing.USED -> "Used Pile";
            case FreeThing.LOST -> "Lost Pile";
            case FreeThing.OUTSIDE -> "Outside the deck";
            default -> null;
        };
    }

    private FreeThing find(int seat, String kind) {
        for (FreeThing thing : _things.values())
            if (thing.owner == seat && kind.equals(thing.kind))
                return thing;
        return null;
    }

    /** One of the seat's own piles; laid out when it is not there. */
    private FreeThing own(Seat seat, String kind) {
        FreeThing found = find(seat.number, kind);
        return found != null ? found : pile(seat.number, kind, place(kind)[0], place(kind)[1]);
    }

    private FreeThing pile(int seat, String kind, double x, double z) {
        double[] spot = at(seat, x, z);
        FreeThing thing = put(seat, spot[0], spot[1], upright(seat));
        thing.kind = kind;
        thing.name = kind == null ? null : nameOf(kind);
        return thing;
    }

    // ---- changes: each one can be taken back

    private FreeThing put(int owner, double x, double z, int turn) {
        if (_things.size() >= MOST_THINGS)
            throw new Refused("The table is full. Put some cards in piles first.");
        FreeThing thing;
        do
            thing = new FreeThing(id("t"));
        while (_things.containsKey(thing.id) || _gone.containsKey(thing.id));
        thing.owner = owner;
        thing.x = round(x);
        thing.z = round(z);
        thing.turn = degrees(turn);
        thing.layer = ++_layer;
        _step.things.put(thing.id, null);
        _things.put(thing.id, thing);
        return thing;
    }

    /** Call it before anything of the thing is changed. */
    private FreeThing edit(FreeThing thing) {
        if (!_step.things.containsKey(thing.id))
            _step.things.put(thing.id, thing.copy());
        return thing;
    }

    private void remove(FreeThing thing) {
        edit(thing);
        for (FreeThing other : _things.values())
            if (thing.id.equals(other.on))
                edit(other).on = thing.on;
        _things.remove(thing.id);
    }

    private List<Held> hand(Seat seat) {
        if (!_step.hands.containsKey(seat.number)) {
            _step.hands.put(seat.number, new ArrayList<>(seat.hand));
            _step.handStamps.put(seat.number, seat.handStamp);
        }
        return seat.hand;
    }

    private void tableChanged() {
        _tableVersion = _partsVersion = ++_version;
    }

    /** All that the step has changed is new now. */
    private void finish() {
        long stamp = ++_stamp;
        _version++;
        _partsVersion = _version;
        for (String id : _step.things.keySet()) {
            FreeThing thing = _things.get(id);
            if (thing == null) {
                _gone.put(id, _version);
                _step.after.put(id, 0L);
            } else {
                thing.version = _version;
                thing.stamp = stamp;
                _step.after.put(id, stamp);
            }
        }
        for (int seat : _step.hands.keySet())
            if (_seats[seat] != null) {
                _seats[seat].handVersion = _version;
                _seats[seat].handStamp = stamp;
                _step.after.put("hand" + seat, stamp);
            }
        for (Seat seat : _seats)
            if (seat != null && seat.look != null && _step.things.containsKey(seat.look.pile))
                lookChanged(seat);
        if (!_step.hands.isEmpty())
            _tableVersion = _version; // the numbers of cards in the hands are there
        while (_gone.size() > 1500) {
            Map.Entry<String, Long> first = _gone.entrySet().iterator().next();
            _goneBefore = Math.max(_goneBefore, first.getValue());
            _gone.remove(first.getKey());
        }
    }

    private void restore(Step step) {
        for (Map.Entry<String, FreeThing> was : step.things.entrySet())
            if (was.getValue() == null)
                _things.remove(was.getKey());
            else {
                _things.put(was.getKey(), was.getValue().copy());
                _gone.remove(was.getKey());
            }
        step.hands.forEach((seat, hand) -> {
            if (_seats[seat] != null) {
                _seats[seat].hand = new ArrayList<>(hand);
                _seats[seat].handStamp = step.handStamps.get(seat);
            }
        });
    }

    // ---- what a player may do

    private boolean mine(Seat seat, FreeThing thing) {
        return thing.owner == seat.number || thing.owner == -1;
    }

    private FreeThing thing(String id) {
        FreeThing thing = id == null ? null : _things.get(id);
        if (thing == null)
            throw new Refused("That card is somewhere else by now.");
        return thing;
    }

    /** What lies there if this player may move it now. */
    private FreeThing touch(Seat seat, String id) {
        FreeThing thing = thing(id);
        if (!mine(seat, thing) && !(_anybody && thing.isCard()))
            throw new Refused(thing.isCard() ? "Only " + nameOf(thing.owner) + " moves this card." : "That is " + nameOf(thing.owner) + "'s pile.");
        if (thing.holder >= 0 && thing.holder != seat.number)
            throw new Refused(nameOf(thing.holder) + " has that one.");
        notLookedThrough(thing, seat.number);
        return thing;
    }

    /** What its owner looks through nobody else changes. Reading what lies there for all to see is no reason to wait. */
    private void notLookedThrough(FreeThing pile, int but) {
        for (Seat other : _seats)
            if (other != null && other.number != but && other.look != null && other.look.pile.equals(pile.id) && mine(other, pile) && !pile.cards.stream().allMatch(Card::up))
                throw new Refused(other.name + " looks through it now.");
    }

    private String nameOf(int seat) {
        return seat < 0 || _seats[seat] == null ? "somebody" : _seats[seat].name;
    }

    private FreeThing touchPile(Seat seat, String id) {
        FreeThing pile = touch(seat, id);
        if (pile.isCounter())
            throw new Refused("That is no pile.");
        return pile;
    }

    /** These and all that is attached to them, each once. */
    private List<FreeThing> group(Collection<FreeThing> roots) {
        Set<FreeThing> all = new LinkedHashSet<>(roots);
        for (boolean more = true; more; ) {
            more = false;
            for (FreeThing thing : _things.values())
                if (thing.on != null && !all.contains(thing) && all.stream().anyMatch(one -> one.id.equals(thing.on)))
                    more = all.add(thing);
        }
        return new ArrayList<>(all);
    }

    private void raise(List<FreeThing> group) {
        group.stream().sorted(Comparator.comparingLong((FreeThing thing) -> thing.layer)).toList().forEach(thing -> edit(thing).layer = ++_layer);
    }

    // ---- what a player does

    /**
     * One step of a player.
     *
     * @param move "do" says what; "n" is a number of its own, so that a step sent twice is done once. See the cases below.
     * @return why it can't be done, or null
     */
    public synchronized String act(String who, JSONObject move, long now) {
        Seat seat = seatOf(who);
        String what = move.getString("do");
        if (seat == null || what == null)
            return "You have no seat here.";
        String number = move.getString("n");
        if (number != null && seat.done.contains(number))
            return null;
        tick(now);
        seat.seen = _lastPerson = now;
        seat.here = true;
        boolean passing = Set.of("drag", "ping", "hold", "letGo").contains(what);
        _step = new Step(seat.number, _turn);
        List<Line> lines = new ArrayList<>(_lines);
        List<JSONObject> events = new ArrayList<>(_events);
        try {
            switch (what) {
                case "hold" -> hold(seat, move, now);
                case "drag" -> drag(seat, move, now);
                case "letGo" -> things(seat, move).forEach(this::letGo);
                case "ping" -> ping(seat, move, now);
                case "move" -> move(seat, move, now);
                case "put" -> put(seat, move, now);
                case "order" -> order(seat, move);
                case "turn" -> turn(seat, move, now);
                case "flip" -> flip(seat, move, now);
                case "flipTop" -> flipTop(seat, move, now);
                case "attach" -> attach(seat, move, now);
                case "stack" -> stack(seat, move, now);
                case "spread" -> spread(seat, move, now);
                case "name" -> name(seat, move, now);
                case "shuffle" -> shuffle(seat, move, now);
                case "cut" -> cut(seat, move, now);
                case "look" -> look(seat, move, now);
                case "closeLook" -> closeLook(seat, move, now);
                case "show" -> show(seat, move, now);
                case "seen" -> seen(seat, move);
                case "destiny" -> destiny(seat, move, now);
                case "destinyDone" -> destinyDone(seat, move, now);
                case "activate" -> pass(seat, FreeThing.RESERVE, FreeThing.FORCE, move, "activates %d Force.", now);
                case "use" -> pass(seat, FreeThing.FORCE, FreeThing.USED, move, "uses %d Force.", now);
                case "lose" -> pass(seat, from(move), FreeThing.LOST, move, "loses %d Force.", now);
                case "retrieve" -> pass(seat, FreeThing.LOST, FreeThing.USED, move, "retrieves %d Force.", now);
                case "recirculate" -> {
                    if (!recirculate(seat))
                        throw new Refused("Your Used Pile is empty.");
                    say(seat, "puts the Used Pile under the Reserve Deck.", now);
                }
                case "endTurn" -> endTurn(seat, now);
                case "mark" -> mark(seat, move, now);
                case "counter" -> counter(seat, move, now);
                case "roll" -> roll(seat, move, now);
                case "start" -> start(seat, now);
                case "ready" -> ready(seat, now);
                case "clear" -> {
                    clear(seat);
                    _steps.clear();
                    say(seat, "takes their cards off the table.", now);
                    tableChanged();
                }
                case "longer" -> {
                    _x0 = Math.max(_x0 - 4, -60);
                    _x1 = Math.min(_x1 + 4, 60);
                    say(seat, "makes the table longer.", now);
                    tableChanged();
                }
                case "undo" -> undo(seat, now);
                case "askUndo" -> askUndo(seat);
                case "answerUndo" -> answerUndo(seat, move, now);
                case "settings" -> settings(seat, move, now);
                case "getUp" -> getUp(seat, now);
                case "free" -> {
                    Seat other = _seats[move.getIntValue("seat") & 7];
                    if (!seat.name.equals(_host) || other == null || other == seat)
                        throw new Refused("Only the host does that.");
                    if (other.here)
                        throw new Refused(other.name + " is still here.");
                    getUp(other, now);
                }
                default -> throw new Refused("Nobody knows how to do that.");
            }
        } catch (RuntimeException e) {
            restore(_step);
            _lines.clear();
            _lines.addAll(lines);
            _events.clear();
            _events.addAll(events);
            return e instanceof Refused ? e.getMessage() : "That did not work.";
        }
        if (number != null) {
            seat.done.add(number);
            if (seat.done.size() > 200)
                seat.done.remove(seat.done.iterator().next());
        }
        if (!_step.things.isEmpty() || !_step.hands.isEmpty()) {
            finish();
            if (!Set.of("undo", "answerUndo", "start", "getUp", "free", "clear", "shuffle", "ready").contains(what)) {
                _steps.add(_step);
                if (_steps.size() > MOST_STEPS)
                    _steps.remove(0);
            }
        }
        if (!passing)
            kept();
        wake();
        return null;
    }

    private List<FreeThing> things(Seat seat, JSONObject move) {
        JSONArray ids = move.getJSONArray("t");
        List<FreeThing> things = new ArrayList<>();
        for (Object id : ids == null ? new JSONArray() : ids) {
            FreeThing thing = touch(seat, String.valueOf(id));
            if (!things.contains(thing))
                things.add(thing);
        }
        return things;
    }

    // ---- moving

    private void hold(Seat seat, JSONObject move, long now) {
        for (FreeThing thing : group(things(seat, move))) {
            if (thing.holder >= 0 && thing.holder != seat.number)
                throw new Refused(nameOf(thing.holder) + " has that one.");
            thing.holder = seat.number;
            thing.heldAt = now;
            thing.liveX = thing.x;
            thing.liveZ = thing.z;
            thing.version = _partsVersion = ++_version;
        }
    }

    private void letGo(FreeThing thing) {
        if (thing.holder < 0)
            return;
        thing.holder = -1;
        thing.version = _partsVersion = ++_version;
    }

    /** Where what somebody holds is at the moment. Nothing is moved by it: that is done by "move" or "put" in the end. */
    private void drag(Seat seat, JSONObject move, long now) {
        for (Object each : move.getJSONArray("m")) {
            JSONArray row = (JSONArray) each;
            FreeThing thing = _things.get(row.getString(0));
            if (thing == null || thing.holder != seat.number)
                continue;
            double dx = clampX(row.getDoubleValue(1)) - thing.x, dz = clampZ(row.getDoubleValue(2)) - thing.z;
            for (FreeThing one : group(List.of(thing)))
                if (one.holder == seat.number) {
                    one.heldAt = now;
                    one.liveX = round(one.x + dx);
                    one.liveZ = round(one.z + dz);
                    one.liveVersion = ++_version;
                }
        }
    }

    private double clampX(double x) {
        return Math.max(-70, Math.min(70, Double.isFinite(x) ? x : 0));
    }

    private static double clampZ(double z) {
        return Math.max(-HALF + .2, Math.min(HALF - .2, Double.isFinite(z) ? z : 0));
    }

    /** m: [[id, x, z], ...] */
    private void move(Seat seat, JSONObject move, long now) {
        Map<FreeThing, double[]> roots = new LinkedHashMap<>();
        for (Object each : move.getJSONArray("m")) {
            JSONArray row = (JSONArray) each;
            roots.put(touch(seat, row.getString(0)), new double[]{clampX(row.getDoubleValue(1)), clampZ(row.getDoubleValue(2))});
        }
        if (roots.isEmpty())
            return;
        double most = 0;
        // what hangs on something that is moved as well comes along with it
        for (FreeThing thing : new ArrayList<>(roots.keySet()))
            for (FreeThing up = thing; up.on != null && _things.get(up.on) != null; ) {
                up = _things.get(up.on);
                if (roots.containsKey(up)) {
                    roots.remove(thing);
                    break;
                }
            }
        for (Map.Entry<FreeThing, double[]> root : roots.entrySet()) {
            FreeThing thing = edit(root.getKey());
            double dx = root.getValue()[0] - thing.x, dz = root.getValue()[1] - thing.z;
            most = Math.max(most, Math.hypot(dx, dz));
            thing.on = null;
            List<FreeThing> group = group(List.of(thing));
            for (FreeThing one : group) {
                edit(one);
                one.x = round(one.x + dx);
                one.z = round(clampZ(one.z + dz));
                one.holder = -1;
                one.destiny = null;
                longEnough(one.x);
            }
            raise(group);
        }
        if (most > .3)
            said(seat, "move", "moves " + (roots.size() == 1 ? said(seat, roots.keySet().iterator().next()) : roots.size() + " cards") + ".", now);
    }

    /** The table grows when something is laid at its end. */
    private void longEnough(double x) {
        double before = _x1 - _x0;
        while (x < _x0 + 1 && _x0 > -72)
            _x0 -= 3;
        while (x > _x1 - 1 && _x1 < 72)
            _x1 += 3;
        if (_x1 - _x0 != before)
            tableChanged();
    }

    // ---- from one place to another

    /** Cards on their way, with what may be said of them. */
    private static final class Lifted {
        final List<Card> cards = new ArrayList<>();
        /** Lifted one after the other from a pile, the top one first; else as they lay, the lowest first. */
        boolean oneByOne;
        boolean fromHand, looked;
        final Set<Integer> owners = new LinkedHashSet<>();
        /** Whether everybody has seen what they are. */
        boolean known = true;
        String where;
    }

    /**
     * Takes cards from where they are. t: things on the table, with what is attached to them; c: cards of my hand; l: cards
     * that I see in a pile; p and k: the first k cards of a pile.
     */
    private Lifted lift(Seat seat, JSONObject move) {
        Lifted lifted = new Lifted();
        List<FreeThing> things = things(seat, move);
        List<FreeThing> group = group(things);
        group.sort(Comparator.comparingLong(thing -> thing.layer));
        for (FreeThing thing : group) {
            if (thing.isCounter())
                continue;
            touch(seat, thing.id);
            lifted.cards.addAll(thing.cards);
            lifted.owners.add(thing.owner);
            lifted.known &= thing.cards.stream().allMatch(Card::up);
            edit(thing);
            thing.cards = new ArrayList<>();
            thing.holder = -1;
            thing.destiny = null;
            if (!thing.hasPlace())
                remove(thing);
        }
        JSONArray keys = move.getJSONArray("c");
        for (Object key : keys == null ? new JSONArray() : keys) {
            Held held = seat.hand.stream().filter(one -> one.key.equals(key)).findFirst().orElse(null);
            if (held == null)
                throw new Refused("That card is not in your hand any more.");
            hand(seat).remove(held);
            lifted.cards.add(held.card);
            lifted.fromHand = true;
            lifted.known = false;
            lifted.owners.add(seat.number);
        }
        keys = move.getJSONArray("l");
        if (keys != null && !keys.isEmpty()) {
            if (seat.look == null)
                throw new Refused("You don't look through a pile now.");
            FreeThing pile = edit(touchPile(seat, seat.look.pile));
            for (Object key : keys) {
                Card card = pile.cards.stream().filter(one -> key.equals(seat.look.keys.get(one.number()))).findFirst().orElse(null);
                if (card == null)
                    throw new Refused("That card is not in the pile any more.");
                pile.cards.remove(card);
                lifted.cards.add(card);
                lifted.known &= card.up();
            }
            lifted.owners.add(pile.owner);
            lifted.looked = true;
            lifted.where = said(seat, pile);
            tidy(pile);
        }
        if (move.getString("p") != null) {
            FreeThing pile = edit(touchPile(seat, move.getString("p")));
            int count = Math.max(1, move.getIntValue("k"));
            if (pile.cards.isEmpty())
                throw new Refused(pile.name == null ? "The pile is empty." : "The " + pile.name + " is empty.");
            for (int i = 0; i < count && !pile.cards.isEmpty(); i++) {
                Card card = move.getBooleanValue("bottom") ? pile.cards.remove(0) : pile.cards.remove(pile.cards.size() - 1);
                lifted.cards.add(card);
                lifted.known &= card.up();
            }
            lifted.owners.add(pile.owner);
            lifted.oneByOne = true;
            lifted.where = said(seat, pile);
            tidy(pile);
        }
        if (lifted.cards.isEmpty())
            throw new Refused("There are no cards to move.");
        return lifted;
    }

    private void tidy(FreeThing pile) {
        if (pile.cards.isEmpty() && !pile.hasPlace())
            remove(pile);
    }

    /**
     * to: "hand", "table" (x and z, or a free place), "seat3" (into that player's hand), one of my piles by its kind, or the id
     * of a pile. under: at the bottom. up: the front up or not; else as is usual there.
     */
    private void put(Seat seat, JSONObject move, long now) {
        String to = String.valueOf(move.getString("to"));
        boolean under = move.getBooleanValue("under");
        Boolean up = move.getBoolean("up");
        FreeThing into = null;
        if (nameOf(to) != null)
            into = own(seat, to);
        else if (!to.equals("hand") && !to.equals("table") && !to.startsWith("seat"))
            into = thing(to);
        if (into != null && into.isCounter())
            throw new Refused("That is no pile.");
        Lifted lifted = lift(seat, move);
        int count = lifted.cards.size();
        String cards = count == 1 ? "a card" : count + " cards", from = lifted.where == null ? lifted.fromHand ? " from hand" : "" : " from " + lifted.where;
        if (to.equals("hand") || to.startsWith("seat")) {
            if (!lifted.owners.stream().allMatch(owner -> owner == seat.number || owner == -1))
                throw new Refused("That card is not yours to take.");
            Seat receiver = to.equals("hand") ? seat : _seats[Integer.parseInt(to.substring(4)) & 7];
            if (receiver == null)
                throw new Refused("Nobody sits there.");
            List<Held> hand = hand(receiver);
            for (Card card : lifted.cards)
                hand.add(new Held(id("h"), card.up(false)));
            String called = lifted.known && count == 1 ? title(lifted.cards.get(0)) : cards;
            if (receiver != seat)
                say(seat, "gives " + receiver.name + " " + called + from + ".", now);
            else if (lifted.oneByOne)
                said(seat, "draw " + lifted.where, "draws " + cards + from + ".", now);
            else
                say(seat, "takes " + called + from + " into hand.", now);
            return;
        }
        if (to.equals("table")) {
            boolean auto = move.get("x") == null, start = seat.starting;
            double x = auto ? 0 : clampX(move.getDoubleValue("x")), z = auto ? 0 : clampZ(move.getDoubleValue("z"));
            boolean known = true;
            for (int i = 0; i < count; i++) {
                Card card = lifted.cards.get(i);
                boolean front = up != null ? up : lifted.fromHand || lifted.looked || card.up();
                card = card.up(front);
                known &= front;
                double[] spot = auto ? room(seat, card, start) : new double[]{x + i * .45, z};
                FreeThing laid = put(seat.number, spot[0], spot[1], upright(seat.number));
                laid.cards.add(card);
                if (wide(laid))
                    laid.turn = degrees(laid.turn - 90);
                longEnough(laid.x);
            }
            say(seat, (lifted.fromHand ? "plays " : "lays down ") + (known ? names(lifted.cards) : count == 1 ? "a card face down" : count + " cards") + from + ".", now);
            return;
        }
        if (_things.get(into.id) != into)
            throw new Refused("Cards can't go into themselves.");
        int owner = into.owner;
        if (!mine(seat, into) && !(_anybody && lifted.owners.stream().allMatch(one -> one == owner)))
            throw new Refused("That is " + nameOf(into.owner) + "'s pile.");
        touch(into);
        edit(into);
        into.holder = -1;
        boolean known = true;
        List<Card> order = new ArrayList<>(lifted.cards);
        if (under && !lifted.oneByOne)
            Collections.reverse(order);
        boolean single = into.isCard(), frontThere = into.top() != null && into.top().up();
        for (Card card : order) {
            boolean front = up != null ? up : into.kind == null ? single || lifted.fromHand ? frontThere : card.up() : into.kind.equals(FreeThing.LOST);
            known &= front;
            Card turned = card.up(front);
            if (under)
                into.cards.add(0, turned);
            else
                into.cards.add(turned);
        }
        if (single) // a card becomes a pile: another thing
            into = again(into);
        say(seat, "puts " + (known || lifted.known ? names(lifted.cards) : cards) + from + (under ? " under " : " on ") + said(seat, into) + ".", now);
    }

    /** Refuses a pile that somebody else uses at the moment. */
    private void touch(FreeThing pile) {
        notLookedThrough(pile, _step.seat);
        if (pile.holder >= 0 && pile.holder != _step.seat)
            throw new Refused(nameOf(pile.holder) + " has that one.");
    }

    /** The same thing under a new id, so that nobody can tell which of its cards was there before. */
    private FreeThing again(FreeThing thing) {
        FreeThing fresh = put(thing.owner, thing.x, thing.z, thing.turn);
        fresh.cards.addAll(thing.cards);
        fresh.name = thing.name;
        remove(thing);
        return fresh;
    }

    private String names(List<Card> cards) {
        if (cards.size() > 3)
            return cards.size() + " cards";
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < cards.size(); i++)
            text.append(i == 0 ? "" : i == cards.size() - 1 ? " and " : ", ").append(title(cards.get(i)));
        return text.toString();
    }

    private String title(Card card) {
        return _kinds.of(card.blueprint()).title();
    }

    /** What to call a thing so that everybody may read it. */
    private String said(Seat seat, FreeThing thing) {
        if (thing.isCounter())
            return "a counter";
        if (thing.isCard())
            return thing.top().up() ? title(thing.top()) : "a face-down card";
        String name = thing.name == null ? null : FreeThing.OUTSIDE.equals(thing.kind) ? "pile outside the deck" : thing.name;
        if (name == null)
            return "a pile";
        return thing.owner >= 0 && thing.owner != seat.number ? nameOf(thing.owner) + "'s " + name : "the " + name;
    }

    /** My hand in another order. */
    private void order(Seat seat, JSONObject move) {
        List<Object> keys = move.getJSONArray("c");
        if (keys != null)
            hand(seat).sort(Comparator.comparingInt(held -> keys.contains(held.key) ? keys.indexOf(held.key) : 999));
    }

    // ---- cards and piles on the table

    private void turn(Seat seat, JSONObject move, long now) {
        int by = Math.floorMod(move.getIntValue("by") / 45 * 45, 360);
        List<FreeThing> things = things(seat, move);
        Set<FreeThing> done = new HashSet<>();
        for (FreeThing root : things) {
            double c = Math.cos(Math.toRadians(by)), s = Math.sin(Math.toRadians(by));
            for (FreeThing thing : group(List.of(root)))
                if (done.add(thing)) {
                    edit(thing);
                    double dx = thing.x - root.x, dz = thing.z - root.z;
                    thing.x = round(root.x + dx * c + dz * s);
                    thing.z = round(root.z - dx * s + dz * c);
                    thing.turn = degrees(thing.turn + by);
                }
        }
        if (!things.isEmpty())
            said(seat, "turn", "turns " + (things.size() == 1 ? said(seat, things.get(0)) : things.size() + " cards") + ".", now);
    }

    private void flip(Seat seat, JSONObject move, long now) {
        for (FreeThing thing : things(seat, move)) {
            if (thing.isCounter() || thing.cards.isEmpty())
                continue;
            if (!mine(seat, thing) && !thing.top().up())
                throw new Refused("Only " + nameOf(thing.owner) + " turns this card over.");
            edit(thing);
            if (!thing.isCard()) { // the whole pile is turned over: its lowest card is on top now
                Collections.reverse(thing.cards);
                thing.cards.replaceAll(card -> card.up(!card.up()));
                say(seat, "turns over " + said(seat, thing) + ".", now);
                continue;
            }
            Card card = thing.top();
            boolean two = card.up() && _kinds.of(card.blueprint()).twoSided(), wide = wide(thing);
            thing.cards.set(0, two ? card.turned() : card.up(!card.up()));
            if (wide != wide(thing))
                thing.turn = degrees(thing.turn + (wide ? 90 : -90));
            thing.destiny = null;
            say(seat, two ? "flips " + title(card) + "." : card.up() ? "turns " + title(card) + " face down." : "turns over a card: " + title(card) + ".", now);
        }
    }

    private void flipTop(Seat seat, JSONObject move, long now) {
        FreeThing pile = edit(touchPile(seat, move.getString("p")));
        if (pile.cards.isEmpty())
            throw new Refused("The pile is empty.");
        Card top = pile.top().up(!pile.top().up());
        pile.cards.set(pile.cards.size() - 1, top);
        say(seat, top.up() ? "turns over the top card of " + said(seat, pile) + ": " + title(top) + "." : "turns the top card of " + said(seat, pile) + " face down.", now);
    }

    /** t goes with "to" from now on, and lies under it so that its upper edge is seen. */
    private void attach(Seat seat, JSONObject move, long now) {
        FreeThing to = touch(seat, move.getString("to"));
        List<FreeThing> things = things(seat, move);
        things.remove(to);
        if (to.isPile() || to.isCounter())
            throw new Refused("Cards can be attached to a card.");
        for (FreeThing up = to; up != null; up = up.on == null ? null : _things.get(up.on))
            if (things.contains(up))
                throw new Refused("It is attached the other way around.");
        for (FreeThing thing : things) {
            if (thing.isPile())
                throw new Refused("A pile can't be attached.");
            int there = (int) _things.values().stream().filter(one -> to.id.equals(one.on) && one != thing).count();
            int reading = degrees(to.turn + (wide(to) ? 90 : 0));
            double out = (wide(to) ? .5 : .7) - .7 + PEEK * (there + 1), way = Math.toRadians(reading);
            double x = to.x - Math.sin(way) * out, z = to.z - Math.cos(way) * out, dx = x - thing.x, dz = z - thing.z;
            for (FreeThing one : group(List.of(thing))) {
                edit(one);
                one.x = round(one.x + dx);
                one.z = round(one.z + dz);
                one.holder = -1;
                one.destiny = null;
            }
            thing.turn = degrees(wide(thing) ? reading - 90 : reading);
            thing.on = to.id;
        }
        // the carrier on top, then what was attached first
        List<FreeThing> group = group(List.of(to));
        Collections.reverse(group);
        for (FreeThing thing : group)
            edit(thing).layer = ++_layer;
        if (!things.isEmpty())
            say(seat, "attaches " + (things.size() == 1 ? said(seat, things.get(0)) : things.size() + " cards") + " to " + said(seat, to) + ".", now);
    }

    /** Makes one pile of them: the one pile among them, or a new one where the lowest lies. */
    private void stack(Seat seat, JSONObject move, long now) {
        List<FreeThing> things = group(things(seat, move));
        things.removeIf(FreeThing::isCounter);
        things.sort(Comparator.comparingLong(thing -> thing.layer));
        if (things.size() < 2)
            throw new Refused("Choose two cards or more.");
        List<FreeThing> piles = things.stream().filter(FreeThing::isPile).toList();
        FreeThing first = piles.size() == 1 ? piles.get(0) : things.get(0);
        Set<Integer> owners = new HashSet<>();
        things.forEach(thing -> owners.add(thing.owner));
        FreeThing pile = piles.size() == 1 ? edit(first) : put(owners.size() == 1 ? first.owner : -1, first.x, first.z, wide(first) ? first.turn + 90 : first.turn);
        int count = 0;
        for (FreeThing thing : things) {
            if (thing == pile)
                continue;
            touch(seat, thing.id);
            edit(thing);
            pile.cards.addAll(thing.cards);
            count += thing.cards.size();
            thing.cards = new ArrayList<>();
            if (!thing.hasPlace())
                remove(thing);
        }
        pile.holder = -1;
        raise(List.of(pile));
        say(seat, piles.size() == 1 ? "puts " + count + (count == 1 ? " card" : " cards") + " on " + said(seat, pile) + "." : "makes a pile of " + count + " cards.", now);
    }

    /** The cards of a pile side by side. */
    private void spread(Seat seat, JSONObject move, long now) {
        FreeThing pile = touchPile(seat, move.getString("p"));
        int count = pile.cards.size();
        if (count < 2)
            throw new Refused("There is nothing to spread.");
        if (count > 30)
            throw new Refused("That is too many cards to spread. Look through the pile instead.");
        edit(pile);
        double step = Math.min(.55, 9.0 / count), way = Math.toRadians(upright(seat.number)), start = -(count - 1) / 2.0 * step;
        List<Card> cards = new ArrayList<>(pile.cards);
        String called = said(seat, pile);
        pile.cards = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            double x = pile.x + Math.cos(way) * (pile.hasPlace() ? -Math.abs(start) * 2 + i * step : start + i * step);
            FreeThing laid = put(pile.owner, clampX(x), pile.hasPlace() ? pile.z - Math.cos(way) * 1.5 : pile.z, upright(seat.number));
            laid.cards.add(cards.get(i));
            longEnough(laid.x);
        }
        if (!pile.hasPlace())
            remove(pile);
        say(seat, "spreads " + called + ": " + count + " cards.", now);
    }

    private void name(Seat seat, JSONObject move, long now) {
        FreeThing pile = touchPile(seat, move.getString("p"));
        if (pile.hasPlace() || pile.isCard())
            throw new Refused("This one keeps its name.");
        String name = text(move.getString("name"));
        edit(pile).name = name.isEmpty() ? null : name;
    }

    private static String text(String given) {
        String text = given == null ? "" : given.replaceAll("\\p{C}", "").strip();
        return text.length() > 24 ? text.substring(0, 24) : text;
    }

    private void shuffle(Seat seat, JSONObject move, long now) {
        FreeThing pile = edit(touchPile(seat, move.getString("p")));
        shuffle(pile);
        say(seat, "shuffles " + said(seat, pile) + ".", now);
    }

    /** Nobody knows the order any more: whoever looked through the pile does not either, and what was done with it can't be taken back. */
    private void shuffle(FreeThing pile) {
        Collections.shuffle(pile.cards, _random);
        for (Seat seat : _seats)
            if (seat != null && seat.look != null && seat.look.pile.equals(pile.id))
                stopLooking(seat);
        _steps.removeIf(step -> step.things.containsKey(pile.id));
    }

    /** Anybody may cut: the others do that after a shuffle. */
    private void cut(Seat seat, JSONObject move, long now) {
        FreeThing pile = thing(move.getString("p"));
        if (pile.cards.size() < 2 || pile.isCounter())
            throw new Refused("There is nothing to cut.");
        touch(pile);
        edit(pile);
        int size = pile.cards.size(), at = move.getIntValue("k");
        if (at < 1 || at >= size)
            at = size < 6 ? 1 + _random.nextInt(size - 1) : size / 4 + _random.nextInt(size / 2);
        Collections.rotate(pile.cards, at);
        say(seat, "cuts " + said(seat, pile) + ".", now);
    }

    // ---- looking

    private void look(Seat seat, JSONObject move, long now) {
        FreeThing pile = thing(move.getString("p"));
        boolean all = move.getIntValue("k") < 1 || move.getIntValue("k") >= pile.cards.size();
        if (pile.cards.isEmpty() || pile.isCounter())
            throw new Refused("There is nothing to look at.");
        // what lies there with its front up may be read by everybody
        if (!mine(seat, pile) && !pile.cards.stream().allMatch(Card::up))
            throw new Refused("That is " + nameOf(pile.owner) + "'s.");
        touch(pile);
        int count = all ? pile.cards.size() : move.getIntValue("k");
        Map<Integer, String> keys = new HashMap<>();
        for (int i = 0; i < count; i++)
            keys.put(pile.cards.get(pile.cards.size() - 1 - i).number(), id("k"));
        seat.look = new Look(pile.id, all, keys);
        lookChanged(seat);
        say(seat, pile.isCard() ? "looks at " + said(seat, pile) + "." : all ? "looks through " + said(seat, pile) + "."
                : "looks at the top " + (count == 1 ? "card" : count + " cards") + " of " + said(seat, pile) + ".", now);
    }

    private void lookChanged(Seat seat) {
        seat.lookVersion = _partsVersion = ++_version;
        tableChanged(); // the others see who looks at what
    }

    private void stopLooking(Seat seat) {
        seat.look = null;
        lookChanged(seat);
    }

    private void closeLook(Seat seat, JSONObject move, long now) {
        if (seat.look == null)
            return;
        FreeThing pile = _things.get(seat.look.pile);
        boolean all = seat.look.all;
        stopLooking(seat);
        if (pile != null && move.getBooleanValue("shuffle")) {
            shuffle(edit(pile));
            say(seat, "shuffles " + said(seat, pile) + ".", now);
        } else if (pile != null && all && pile.cards.size() > 1 && !pile.cards.stream().allMatch(Card::up))
            say(seat, "puts " + said(seat, pile) + " back without shuffling.", now);
    }

    /** c: cards of my hand, or nothing for the whole hand; to: a seat, or nothing for everybody. */
    private void show(Seat seat, JSONObject move, long now) {
        List<Object> keys = move.getJSONArray("c");
        JSONArray cards = new JSONArray();
        List<Card> chosen = new ArrayList<>();
        for (Held held : seat.hand)
            if (keys == null || keys.contains(held.key)) {
                cards.add(front(held.card, null));
                chosen.add(held.card);
            }
        if (chosen.isEmpty())
            throw new Refused("There is no card to show.");
        Integer to = move.getInteger("to");
        Seat only = to == null ? null : _seats[to & 7];
        if (to != null && (only == null || only == seat))
            throw new Refused("Nobody sits there.");
        for (Seat other : _seats)
            if (other != null && other != seat && (only == null || other == only)) {
                JSONObject shown = new JSONObject(true);
                shown.put("id", id("s"));
                shown.put("from", seat.name);
                shown.put("hand", keys == null);
                shown.put("cards", cards);
                other.shown.add(shown);
                if (other.shown.size() > 5)
                    other.shown.remove(0);
                other.shownVersion = _partsVersion = ++_version;
            }
        String what = keys == null ? "their hand" : chosen.size() == 1 ? "a card" : chosen.size() + " cards";
        say(seat, only == null ? "shows everybody " + (keys == null ? "their hand" : names(chosen)) + "." : "shows " + only.name + " " + what + ".", now);
    }

    private void seen(Seat seat, JSONObject move) {
        String id = move.getString("id");
        seat.shown.removeIf(shown -> id == null || id.equals(((JSONObject) shown).getString("id")));
        seat.shownVersion = _partsVersion = ++_version;
    }

    // ---- helps for the card game

    private void destiny(Seat seat, JSONObject move, long now) {
        FreeThing pile = move.getString("p") != null ? touchPile(seat, move.getString("p")) : own(seat, FreeThing.RESERVE);
        if (pile.cards.isEmpty())
            throw new Refused("There is no card to draw for destiny.");
        edit(pile);
        Card card = pile.cards.remove(pile.cards.size() - 1).up(true);
        int before = (int) _things.values().stream().filter(one -> one.destiny != null && one.owner == seat.number).count();
        double[] spot = at(seat.number, 2.6 - before * 1.1, 3.8);
        FreeThing laid = put(seat.number, spot[0], spot[1], upright(seat.number));
        laid.cards.add(card);
        laid.destiny = _kinds.of(card.blueprint()).destiny();
        tidy(pile);
        JSONObject event = event("destiny", seat, now);
        event.put("card", front(card, null));
        event.put("title", title(card));
        event.put("number", laid.destiny);
        say(seat, "draws destiny: " + laid.destiny + " (" + title(card) + ").", now);
    }

    private void destinyDone(Seat seat, JSONObject move, long now) {
        List<FreeThing> drawn = _things.values().stream().filter(one -> one.destiny != null && one.owner == seat.number && one.isCard()).toList();
        if (drawn.isEmpty())
            return;
        String to = FreeThing.LOST.equals(move.getString("to")) ? FreeThing.LOST : FreeThing.USED;
        FreeThing pile = edit(own(seat, to));
        for (FreeThing one : drawn) {
            pile.cards.add(one.top().up(to.equals(FreeThing.LOST)));
            remove(one);
        }
        say(seat, "puts " + (drawn.size() == 1 ? "the destiny card" : drawn.size() + " destiny cards") + " on the " + pile.name + ".", now);
    }

    private static String from(JSONObject move) {
        String from = move.getString("from");
        return FreeThing.FORCE.equals(from) || FreeThing.USED.equals(from) ? from : FreeThing.RESERVE;
    }

    /** Cards from the top of one of my piles to the top of another, one after the other. */
    private void pass(Seat seat, String from, String to, JSONObject move, String words, long now) {
        FreeThing source = own(seat, from), target = own(seat, to);
        int wanted = Math.max(1, Math.min(60, move.getIntValue("k"))), count = Math.min(wanted, source.cards.size());
        if (count == 0)
            throw new Refused("Your " + source.name + " is empty.");
        touch(source);
        touch(target);
        edit(source);
        edit(target);
        for (int i = 0; i < count; i++)
            target.cards.add(source.cards.remove(source.cards.size() - 1).up(to.equals(FreeThing.LOST)));
        say(seat, String.format(words, count) + (count < wanted ? " The " + source.name + " is empty." : ""), now);
    }

    private boolean recirculate(Seat seat) {
        FreeThing used = find(seat.number, FreeThing.USED);
        if (used == null || used.cards.isEmpty())
            return false;
        FreeThing reserve = own(seat, FreeThing.RESERVE);
        touch(used);
        touch(reserve);
        edit(used);
        edit(reserve);
        for (int i = used.cards.size() - 1; i >= 0; i--)
            reserve.cards.add(0, used.cards.get(i).up(false));
        used.cards.clear();
        return true;
    }

    private int next(int seat) {
        for (int i = 1; i <= SEATS; i++) {
            Seat other = _seats[(seat + i) % SEATS];
            if (other != null && other.deck)
                return other.number;
        }
        return -1;
    }

    /** At the end of each turn everybody's Used Pile goes under their Reserve Deck. */
    private void endTurn(Seat seat, long now) {
        if (_turn >= 0 && _turn != seat.number && _seats[_turn] != null && _seats[_turn].here)
            throw new Refused("It is " + nameOf(_turn) + "'s turn.");
        for (Seat each : _seats)
            if (each != null && each.deck) {
                for (FreeThing one : new ArrayList<>(_things.values()))
                    if (one.destiny != null && one.owner == each.number && one.isCard()) { // drawn destinies that still lie there
                        edit(own(each, FreeThing.USED)).cards.add(one.top().up(false));
                        remove(one);
                    }
                recirculate(each);
            }
        _turn = next(seat.number);
        tableChanged();
        say(seat, "ends the turn. The Used Piles go under the Reserve Decks." + (_turn >= 0 && _turn != seat.number ? " " + nameOf(_turn) + " is up." : ""), now);
    }

    /** Sets everybody's deck out for a game: an Objective on the table, and each player looks for the cards they start with. */
    private void start(Seat seat, long now) {
        List<Seat> playing = Arrays.stream(_seats).filter(one -> one != null && one.deck).toList();
        if (playing.isEmpty())
            throw new Refused("Nobody has a deck on the table yet.");
        for (FreeThing thing : _things.values())
            if (thing.holder >= 0 && thing.holder != seat.number)
                throw new Refused(nameOf(thing.holder) + " still holds a card.");
        Map<Integer, List<Card>> decks = new LinkedHashMap<>(), outside = new LinkedHashMap<>();
        for (Seat each : playing) {
            decks.put(each.number, new ArrayList<>());
            outside.put(each.number, new ArrayList<>());
        }
        for (FreeThing thing : new ArrayList<>(_things.values())) {
            if (thing.isCounter())
                continue;
            for (Card card : thing.cards)
                if (FreeThing.OUTSIDE.equals(thing.kind))
                    outside.get(decks.containsKey(card.owner()) ? card.owner() : playing.get(0).number).add(card.up(false));
                else
                    decks.get(decks.containsKey(card.owner()) ? card.owner() : playing.get(0).number).add(card.up(false));
            remove(thing);
        }
        for (Seat each : _seats)
            if (each != null) {
                for (Held held : each.hand)
                    decks.get(decks.containsKey(held.card.owner()) ? held.card.owner() : playing.get(0).number).add(held.card.up(false));
                hand(each).clear();
                stopLooking(each);
            }
        for (Seat each : playing) {
            List<Card> deck = decks.get(each.number);
            deck.sort(Comparator.comparingInt(Card::number).reversed()); // as the deck was brought, so that the start is found easily
            List<Card> objectives = deck.stream().filter(card -> _kinds.of(card.blueprint()).objective()).toList();
            if (objectives.size() == 1) {
                deck.remove(objectives.get(0));
                double[] spot = at(each.number, -8.1, 5.35);
                put(each.number, spot[0], spot[1], upright(each.number)).cards.add(objectives.get(0).up(true));
            }
            own(each, FreeThing.RESERVE).cards.addAll(deck);
            own(each, FreeThing.FORCE);
            own(each, FreeThing.USED);
            own(each, FreeThing.LOST);
            if (!outside.get(each.number).isEmpty())
                own(each, FreeThing.OUTSIDE).cards.addAll(outside.get(each.number));
            each.starting = true;
            Map<Integer, String> keys = new HashMap<>();
            deck.forEach(card -> keys.put(card.number(), id("k")));
            each.look = new Look(own(each, FreeThing.RESERVE).id, true, keys);
        }
        _steps.clear();
        _game = true;
        _turn = playing.stream().filter(one -> one.dark).findFirst().orElse(playing.get(0)).number;
        tableChanged();
        say(seat, "starts a Star Wars CCG game. Everybody chooses the cards they start with.", now);
    }

    /** The starting cards lie there: shuffle and draw eight. */
    private void ready(Seat seat, long now) {
        if (!seat.starting)
            throw new Refused("You have started already.");
        seat.starting = false;
        FreeThing reserve = edit(own(seat, FreeThing.RESERVE));
        seat.look = null;
        seat.lookVersion = ++_version;
        shuffle(reserve);
        List<Held> hand = hand(seat);
        int count = Math.min(8, reserve.cards.size());
        for (int i = 0; i < count; i++)
            hand.add(new Held(id("h"), reserve.cards.remove(reserve.cards.size() - 1)));
        tableChanged();
        say(seat, "shuffles and draws " + count + " cards.", now);
    }

    // ---- counters, dice and pointing

    /** k: the number, or nothing for no marker; by: so much more or less. */
    private void mark(Seat seat, JSONObject move, long now) {
        FreeThing thing = touch(seat, move.getString("t"));
        Integer number = move.get("by") == null ? move.getInteger("k") : Integer.valueOf((thing.mark == null ? 0 : thing.mark) + move.getIntValue("by"));
        edit(thing).mark = number == null && !thing.isCounter() ? null : Math.max(-999, Math.min(999, number == null ? 0 : number));
        said(seat, "mark " + thing.id, number == null ? "takes the marker off " + said(seat, thing) + "." : "sets " + (thing.isCounter() ? thing.name == null ? "a counter" : thing.name : "the marker on " + said(seat, thing)) + " to " + thing.mark + ".", now);
    }

    /** A new counter at x, z; or with t one that is taken away. */
    private void counter(Seat seat, JSONObject move, long now) {
        if (move.getString("t") != null) {
            FreeThing counter = touch(seat, move.getString("t"));
            if (!counter.isCounter())
                throw new Refused("That is no counter.");
            remove(counter);
            say(seat, "takes a counter away.", now);
            return;
        }
        double[] spot = move.get("x") == null ? at(seat.number, 0, 4) : new double[]{clampX(move.getDoubleValue("x")), clampZ(move.getDoubleValue("z"))};
        FreeThing counter = put(-1, spot[0], spot[1], 0);
        counter.kind = "counter";
        counter.mark = Math.max(-999, Math.min(999, move.getIntValue("k")));
        String name = text(move.getString("name"));
        counter.name = name.isEmpty() ? null : name;
        say(seat, "lays down a counter" + (name.isEmpty() ? "." : ": " + name + "."), now);
    }

    private void roll(Seat seat, JSONObject move, long now) {
        int sides = move.getIntValue("sides");
        if (sides != 2 && sides != 6 && sides != 20)
            throw new Refused("There is no such die.");
        int rolled = 1 + _random.nextInt(sides);
        JSONObject event = event("roll", seat, now);
        event.put("sides", sides);
        event.put("number", rolled);
        say(seat, sides == 2 ? "flips a coin: " + (rolled == 1 ? "heads" : "tails") + "." : "rolls a " + sides + "-sided die: " + rolled + ".", now);
    }

    private void ping(Seat seat, JSONObject move, long now) {
        JSONObject event = event("ping", seat, now);
        event.put("x", clampX(move.getDoubleValue("x")));
        event.put("z", clampZ(move.getDoubleValue("z")));
    }

    /** Something that is seen for a moment. */
    private JSONObject event(String kind, Seat seat, long now) {
        JSONObject event = new JSONObject(true);
        event.put("v", _partsVersion = ++_version);
        event.put("at", now);
        event.put("kind", kind);
        event.put("seat", seat.number);
        event.put("who", seat.name);
        _events.add(event);
        while (_events.size() > 40)
            _events.remove(0);
        return event;
    }

    // ---- taking back

    private void undo(Seat seat, long now) {
        Step last = null;
        for (Step step : _steps)
            if (step.seat == seat.number)
                last = step;
        if (last == null)
            throw new Refused("There is nothing to take back.");
        takeBack(last, seat, now);
    }

    private void takeBack(Step step, Seat seat, long now) {
        for (Map.Entry<String, Long> after : step.after.entrySet()) {
            long stamp;
            if (after.getKey().startsWith("hand")) {
                Seat hand = _seats[Integer.parseInt(after.getKey().substring(4))];
                stamp = hand == null ? -1 : hand.handStamp;
            } else {
                FreeThing thing = _things.get(after.getKey());
                stamp = thing == null ? 0 : thing.stamp;
                if (thing != null && thing.holder >= 0 && thing.holder != seat.number)
                    throw new Refused(nameOf(thing.holder) + " has one of these cards.");
            }
            if (stamp != after.getValue())
                throw new Refused("Something else was done with these cards since.");
        }
        restore(step);
        _steps.remove(step);
        // what was there before has its old stamp again, so the step before this one can be taken back too
        _version++;
        _partsVersion = _version;
        for (String id : step.things.keySet()) {
            FreeThing thing = _things.get(id);
            if (thing == null)
                _gone.put(id, _version);
            else {
                thing.version = _version;
                thing.holder = -1;
            }
        }
        for (int hand : step.hands.keySet())
            if (_seats[hand] != null)
                _seats[hand].handVersion = _version;
        for (Seat each : _seats)
            if (each != null && each.look != null)
                if (_things.containsKey(each.look.pile))
                    lookChanged(each);
                else
                    stopLooking(each);
        _turn = step.turn;
        tableChanged();
        say(seat, "takes back: " + (step.seat == seat.number ? "" : nameOf(step.seat) + " ") + step.text, now);
    }

    private void askUndo(Seat seat) {
        if (_steps.isEmpty())
            throw new Refused("There is nothing to take back.");
        Step last = _steps.get(_steps.size() - 1);
        if (last.seat == seat.number)
            throw new Refused("The last step was your own.");
        if (_seats[last.seat] == null || !_seats[last.seat].here)
            throw new Refused(nameOf(last.seat) + " is not here to say yes.");
        _askFrom = seat.number;
        _askOf = last.seat;
        _askStep = last;
        tableChanged();
    }

    private void answerUndo(Seat seat, JSONObject move, long now) {
        if (_askOf != seat.number || _askStep == null)
            return;
        Step step = _askStep;
        _askStep = null;
        _askFrom = _askOf = -1;
        tableChanged();
        if (!move.getBooleanValue("yes"))
            say(seat, "does not want to take it back.", now);
        else if (!_steps.contains(step))
            throw new Refused("It can't be taken back any more.");
        else
            takeBack(step, seat, now);
    }

    // ---- the table itself

    private void settings(Seat seat, JSONObject move, long now) {
        if (!seat.name.equals(_host))
            throw new Refused("Only the host changes the table.");
        if (move.getBoolean("anybody") != null && _anybody != move.getBooleanValue("anybody")) {
            _anybody = move.getBooleanValue("anybody");
            say(seat, _anybody ? "lets everybody move the cards on the table." : "wants everybody to move only their own cards.", now);
        }
        if (move.getBoolean("watch") != null && _watch != move.getBooleanValue("watch")) {
            _watch = move.getBooleanValue("watch");
            if (!_watch)
                _watchers.clear();
            say(seat, _watch ? "lets others watch." : "wants nobody to watch.", now);
        }
        if (move.getBoolean("open") != null)
            _open = move.getBooleanValue("open");
        tableChanged();
    }

    /**
     * Lays a deck on the table: the Reserve Deck of this seat, as it is in the list, and the cards outside it.
     *
     * @return why it can't be done, or null
     */
    public synchronized String bringDeck(String who, List<String> cards, List<String> outside, long now) {
        Seat seat = seatOf(who);
        if (seat == null)
            return "You have no seat here.";
        if (seat.deck)
            return "You have a deck on the table. Take it off first.";
        if (cards.isEmpty())
            return "This deck is empty.";
        if (cards.size() + outside.size() > MOST_CARDS)
            return "This deck has too many cards for the table.";
        _step = new Step(seat.number, _turn);
        int dark = 0;
        FreeThing reserve = edit(own(seat, FreeThing.RESERVE));
        for (String card : cards) {
            reserve.cards.add(0, new Card(_nextCard++, card, seat.number, false, false));
            dark += _kinds.of(card).dark() ? 1 : -1;
        }
        own(seat, FreeThing.FORCE);
        own(seat, FreeThing.USED);
        own(seat, FreeThing.LOST);
        if (!outside.isEmpty()) {
            FreeThing pile = edit(own(seat, FreeThing.OUTSIDE));
            for (String card : outside)
                pile.cards.add(0, new Card(_nextCard++, card, seat.number, false, false));
        }
        seat.deck = true;
        seat.dark = dark > 0;
        finish();
        say(seat, "brings a " + (seat.dark ? "Dark" : "Light") + " Side deck of " + cards.size() + " cards.", now);
        tableChanged();
        kept();
        wake();
        return null;
    }

    /** All cards that this seat has brought go away, wherever they are. */
    private void clear(Seat seat) {
        Predicate<Card> own = card -> card.owner() == seat.number;
        for (FreeThing thing : new ArrayList<>(_things.values())) {
            if (thing.cards.stream().anyMatch(own)) {
                edit(thing).cards.removeIf(own);
                if (thing.cards.isEmpty() && !thing.hasPlace())
                    remove(thing);
            }
            if (thing.hasPlace() && !thing.isCounter() && thing.owner == seat.number && thing.cards.isEmpty() && _things.containsKey(thing.id))
                remove(thing);
        }
        for (Seat each : _seats)
            if (each != null && each.hand.stream().anyMatch(held -> own.test(held.card)))
                hand(each).removeIf(held -> own.test(held.card));
        seat.look = null;
        seat.lookVersion = ++_version;
        seat.deck = seat.starting = false;
    }

    // ---- the log

    private void say(Seat seat, String text, long now) {
        if (_step != null)
            _step.text = text;
        add(new Line(_line++, _partsVersion = ++_version, seat.number, null, seat.name + " " + text, now));
    }

    /** As say, but one line for the same thing done again and again. */
    private void said(Seat seat, String about, String text, long now) {
        _step.text = text;
        Line last = _lines.isEmpty() ? null : _lines.get(_lines.size() - 1);
        if (last != null && last.seat == seat.number && about.equals(last.about) && !about.startsWith("draw")) {
            _lines.set(_lines.size() - 1, new Line(last.id, _partsVersion = ++_version, seat.number, about, seat.name + " " + text, now));
            return;
        }
        add(new Line(_line++, _partsVersion = ++_version, seat.number, about, seat.name + " " + text, now));
    }

    private void add(Line line) {
        _lines.add(line);
        if (_lines.size() > MOST_LINES)
            _lines.remove(0);
    }

    // ---- what a client hears

    /** Somebody's page has asked; who is away, and what was held too long. */
    private void tick(long now) {
        for (Seat seat : _seats)
            if (seat != null) {
                boolean here = now - seat.seen < AWAY_MS;
                if (here != seat.here) {
                    seat.here = here;
                    if (!here && seat.look != null && !seat.starting)
                        stopLooking(seat);
                    tableChanged();
                }
            }
        for (FreeThing thing : _things.values())
            if (thing.holder >= 0 && now - thing.heldAt > HOLD_MS)
                letGo(thing);
        _watchers.values().removeIf(seen -> now - seen > AWAY_MS);
    }

    /**
     * The table as this person may see it.
     *
     * @param viewer somebody with a seat, or a watcher
     * @param since  what an earlier answer said in "at"; then only what is new since is in it, and "whole" is missing
     */
    public synchronized JSONObject view(String viewer, String since, long now) {
        Seat me = seatOf(viewer);
        if (me != null) {
            me.seen = _lastPerson = now;
            if (!me.here) {
                me.here = true;
                tableChanged();
            }
        } else if (_watchers.put(viewer, now) == null)
            tableChanged();
        tick(now);
        long from = versionOf(since);
        JSONObject view = new JSONObject(true);
        view.put("at", _epoch + "." + _version);
        if (from == 0)
            view.put("whole", true);
        if (_tableVersion > from)
            view.put("table", table(me));
        JSONArray things = new JSONArray(), live = new JSONArray(), gone = new JSONArray();
        for (FreeThing thing : _things.values())
            if (thing.version > from)
                things.add(thing(thing));
            else if (thing.holder >= 0 && thing.liveVersion > from && (me == null || thing.holder != me.number))
                live.add(new JSONArray(Arrays.asList(thing.id, thing.liveX, thing.liveZ)));
        if (from > 0)
            _gone.forEach((id, version) -> {
                if (version > from)
                    gone.add(id);
            });
        if (!things.isEmpty())
            view.put("things", things);
        if (!live.isEmpty())
            view.put("live", live);
        if (!gone.isEmpty())
            view.put("gone", gone);
        if (me != null) {
            if (me.handVersion > from || from == 0) {
                JSONArray hand = new JSONArray();
                me.hand.forEach(held -> hand.add(front(held.card, held.key)));
                view.put("hand", hand);
            }
            if (me.lookVersion > from || from == 0) {
                JSONObject look = look(me);
                if (look != null || from > 0)
                    view.put("look", look == null ? false : look);
            }
            if (me.shownVersion > from && !(from == 0 && me.shown.isEmpty()))
                view.put("shown", new JSONArray(me.shown));
        }
        JSONArray lines = new JSONArray(), events = new JSONArray();
        for (Line line : _lines)
            if (line.version > from && (from > 0 || line.id > _line - 80))
                lines.add(new JSONArray(Arrays.asList(line.id, line.seat, line.text, line.at)));
        for (JSONObject event : _events)
            if (from > 0 && event.getLongValue("v") > from && now - event.getLongValue("at") < 8_000 && !("ping".equals(event.get("kind")) && me != null && event.getIntValue("seat") == me.number))
                events.add(event);
        if (!lines.isEmpty())
            view.put("log", lines);
        if (!events.isEmpty())
            view.put("events", events);
        return view;
    }

    private long versionOf(String since) {
        if (since == null || !since.startsWith(_epoch + "."))
            return 0;
        try {
            long version = Long.parseLong(since.substring(_epoch.length() + 1));
            return version > _version || version < _goneBefore ? 0 : Math.max(0, version);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private JSONObject table(Seat me) {
        JSONObject table = new JSONObject(true);
        table.put("code", _code);
        table.put("host", _host);
        table.put("me", me == null ? null : me.number);
        table.put("anybody", _anybody);
        table.put("watch", _watch);
        table.put("open", _open);
        table.put("game", _game);
        table.put("turn", _turn);
        table.put("x0", _x0);
        table.put("x1", _x1);
        table.put("half", HALF);
        table.put("watchers", new JSONArray(new ArrayList<>(_watchers.keySet())));
        JSONArray seats = new JSONArray();
        for (Seat seat : _seats)
            if (seat != null) {
                JSONObject row = new JSONObject(true);
                row.put("seat", seat.number);
                row.put("name", seat.name);
                row.put("x", middle(seat.number));
                row.put("far", far(seat.number));
                row.put("here", seat.here);
                row.put("hand", seat.hand.size());
                row.put("deck", seat.deck);
                row.put("dark", seat.dark);
                row.put("starting", seat.starting);
                row.put("looks", seat.look == null ? null : seat.look.pile);
                if (seat.worn != null)
                    row.put("look", seat.worn);
                seats.add(row);
            }
        table.put("seats", seats);
        if (_askStep != null) {
            JSONObject ask = new JSONObject(true);
            ask.put("from", nameOf(_askFrom));
            ask.put("of", _askOf);
            ask.put("text", nameOf(_askOf) + " " + _askStep.text);
            table.put("ask", ask);
        }
        return table;
    }

    /** A card whose front this person sees. */
    private JSONObject front(Card card, String key) {
        JSONObject json = new JSONObject(true);
        if (key != null)
            json.put("k", key);
        json.put("b", card.blueprint());
        if (card.other())
            json.put("other", 1);
        CardKinds.Kind kind = _kinds.of(card.blueprint());
        if (kind.wide())
            json.put("wide", 1);
        if (kind.location())
            json.put("place", 1);
        if (kind.dark())
            json.put("dark", 1);
        return json;
    }

    private JSONObject thing(FreeThing thing) {
        JSONObject json = new JSONObject(true);
        json.put("i", thing.id);
        json.put("v", thing.version);
        json.put("x", thing.x);
        json.put("z", thing.z);
        if (thing.holder >= 0) {
            json.put("held", thing.holder);
            json.put("lx", thing.liveX);
            json.put("lz", thing.liveZ);
        }
        json.put("r", thing.turn);
        json.put("l", thing.layer);
        json.put("o", thing.owner);
        if (thing.kind != null)
            json.put("kind", thing.kind);
        if (thing.name != null)
            json.put("name", thing.name);
        if (thing.on != null)
            json.put("on", thing.on);
        if (thing.mark != null)
            json.put("mark", thing.mark);
        if (thing.destiny != null)
            json.put("destiny", thing.destiny);
        if (!thing.isCounter())
            json.put("n", thing.cards.size());
        Card top = thing.top();
        if (top != null)
            if (top.up())
                json.put("top", front(top, null));
            else {
                JSONObject back = new JSONObject(true);
                if (_kinds.of(top.blueprint()).dark())
                    back.put("dark", 1);
                json.put("top", back);
            }
        return json;
    }

    private JSONObject look(Seat me) {
        FreeThing pile = me.look == null ? null : _things.get(me.look.pile);
        if (pile == null)
            return null;
        JSONObject look = new JSONObject(true);
        look.put("pile", pile.id);
        look.put("name", pile.name);
        look.put("all", me.look.all);
        JSONArray cards = new JSONArray();
        for (int i = pile.cards.size() - 1; i >= 0; i--) {
            String key = me.look.keys.get(pile.cards.get(i).number());
            if (key != null)
                cards.add(front(pile.cards.get(i), key));
        }
        look.put("cards", cards);
        return look;
    }

    // ---- pages that wait for news

    /** True when there is news for this person since then; else the request is told when there is. */
    public synchronized boolean waits(String viewer, String since, WaitingRequest request) {
        long from = versionOf(since);
        if (from == 0 || news(viewer, from))
            return true;
        _waiting.add(new Waiting(viewer, from, request));
        return false;
    }

    public synchronized void waitsNoMore(WaitingRequest request) {
        _waiting.removeIf(one -> one.request == request);
    }

    private boolean news(String viewer, long from) {
        if (_partsVersion > from || _tableVersion > from)
            return true;
        Seat me = seatOf(viewer);
        for (FreeThing thing : _things.values())
            if (thing.holder >= 0 && thing.liveVersion > from && (me == null || thing.holder != me.number))
                return true;
        return false;
    }

    private void wake() {
        List<Waiting> told = new ArrayList<>();
        for (Waiting one : _waiting)
            if (news(one.viewer, one.since))
                told.add(one);
        _waiting.removeAll(told);
        told.forEach(one -> one.request.processRequest());
    }

    private void kept() {
        _keeper.accept(this);
        wake();
    }

    // ---- kept in a file

    synchronized JSONObject save() {
        JSONObject json = new JSONObject(true);
        json.put("code", _code);
        json.put("host", _host);
        json.put("open", _open);
        json.put("watch", _watch);
        json.put("anybody", _anybody);
        json.put("game", _game);
        json.put("turn", _turn);
        json.put("x0", _x0);
        json.put("x1", _x1);
        json.put("version", _version);
        json.put("layer", _layer);
        json.put("line", _line);
        json.put("next", _nextCard);
        json.put("last", _lastPerson);
        JSONArray seats = new JSONArray(), things = new JSONArray(), lines = new JSONArray();
        for (Seat seat : _seats)
            if (seat != null) {
                JSONObject row = new JSONObject(true);
                row.put("seat", seat.number);
                row.put("name", seat.name);
                row.put("dark", seat.dark);
                row.put("deck", seat.deck);
                row.put("starting", seat.starting);
                JSONArray hand = new JSONArray();
                seat.hand.forEach(held -> hand.add(held.card.save()));
                row.put("hand", hand);
                row.put("looks", seat.look != null && seat.look.all ? seat.look.pile : null);
                row.put("worn", seat.worn);
                row.put("done", new JSONArray(new ArrayList<>(seat.done)));
                seats.add(row);
            }
        _things.values().forEach(thing -> things.add(thing.save()));
        for (Line line : _lines)
            lines.add(new JSONArray(Arrays.asList(line.id, line.seat, line.text, line.at)));
        json.put("seats", seats);
        json.put("things", things);
        json.put("lines", lines);
        return json;
    }

    static FreeTable load(JSONObject json, CardKinds kinds, Random random) {
        return new FreeTable(json, kinds, random);
    }

    private FreeTable(JSONObject json, CardKinds kinds, Random random) {
        _code = json.getString("code");
        _kinds = kinds;
        _random = random;
        _epoch = id("");
        _host = json.getString("host");
        _open = json.getBooleanValue("open");
        _watch = json.getBooleanValue("watch");
        _anybody = json.getBooleanValue("anybody");
        _game = json.getBooleanValue("game");
        _turn = json.getIntValue("turn");
        _x0 = json.getDoubleValue("x0");
        _x1 = json.getDoubleValue("x1");
        _version = _tableVersion = _partsVersion = json.getLongValue("version") + 1;
        _layer = json.getLongValue("layer");
        _line = json.getLongValue("line");
        _nextCard = json.getIntValue("next");
        _lastPerson = json.getLongValue("last");
        for (Object each : json.getJSONArray("things")) {
            FreeThing thing = FreeThing.load((JSONObject) each);
            _things.put(thing.id, thing);
        }
        for (Object each : json.getJSONArray("seats")) {
            JSONObject row = (JSONObject) each;
            Seat seat = _seats[row.getIntValue("seat")] = new Seat(row.getIntValue("seat"), row.getString("name"));
            seat.dark = row.getBooleanValue("dark");
            seat.deck = row.getBooleanValue("deck");
            seat.starting = row.getBooleanValue("starting");
            seat.worn = row.getJSONObject("worn");
            for (Object card : row.getJSONArray("hand"))
                seat.hand.add(new Held(id("h"), Card.load((JSONArray) card)));
            row.getJSONArray("done").forEach(number -> seat.done.add(String.valueOf(number)));
            FreeThing pile = row.getString("looks") == null ? null : _things.get(row.getString("looks"));
            if (pile != null) {
                Map<Integer, String> keys = new HashMap<>();
                pile.cards.forEach(card -> keys.put(card.number(), id("k")));
                seat.look = new Look(pile.id, true, keys);
            }
        }
        for (Object each : json.getJSONArray("lines")) {
            JSONArray row = (JSONArray) each;
            _lines.add(new Line(row.getLongValue(0), _version, row.getIntValue(1), null, row.getString(2), row.getLongValue(3)));
        }
    }

    // ---- for the tests

    /** The number of every card at the table, wherever it is. */
    synchronized List<Integer> allCards() {
        List<Integer> all = new ArrayList<>();
        _things.values().forEach(thing -> thing.cards.forEach(card -> all.add(card.number())));
        for (Seat seat : _seats)
            if (seat != null)
                seat.hand.forEach(held -> all.add(held.card.number()));
        return all;
    }

    synchronized List<Card> pileOf(String who, String kind) {
        FreeThing pile = find(seatOf(who).number, kind);
        return pile == null ? List.of() : new ArrayList<>(pile.cards);
    }
}
