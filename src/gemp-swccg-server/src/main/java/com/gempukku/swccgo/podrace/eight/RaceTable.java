package com.gempukku.swccgo.podrace.eight;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.crowd.CrowdRecords;
import com.gempukku.swccgo.crowd.CrowdTable;
import com.gempukku.swccgo.logic.podrace.PitCard;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.podrace.PodraceRacers;
import com.gempukku.swccgo.podrace.PodraceTableHost;
import com.gempukku.swccgo.podrace.eight.RaceCards.Card;
import com.gempukku.swccgo.podrace.eight.RaceField.Option;
import com.gempukku.swccgo.podrace.eight.RaceField.Racer;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * One Podrace for up to eight (#2021): who sits in which Podracer, the clock, and what each person may see. The rules are
 * in {@link RaceField}. People line up on the grid, the host starts, and racers of the house drive what is empty. Who
 * leaves hands their Podracer to the house; who comes while a race is on watches it and is in the next one. That is a new
 * table with the same code ({@link RaceTables#again}).
 *
 * <p>The table has no clock of its own: {@link #tick} moves it on whenever somebody looks. Everything takes the time as a
 * parameter. Nobody is waited for twice: who lets the time run out two legs in a row is no longer waited for until they
 * choose something again.</p>
 */
public final class RaceTable implements CrowdTable {
    public static final int SEATS = 8;
    /** The start lights; how long the draws of a leg are shown before the clock of the pits runs; and that clock. */
    static final long LIGHTS_MS = 3_200, DRAWS_MS = 3_400, PITS_MS = 20_000;
    /** The choices are shown one after the other: so long each, and at most so long together. */
    static final long SHOW_MS = 700, SHOW_PIT_MS = 1_700, SHOW_MOST_MS = 13_500;
    /** With nobody to wait for, the pits stay open for so long. */
    private static final long ASLEEP_MS = 1_500;
    /** A person whose page has not asked for this long is gone. */
    static final long AWAY_MS = 150_000;
    private static final int MOST_MISSED = 2;
    private static final long SAYS_MS = 5_500;
    /** If the host does not start the next race, everybody may after this time. */
    static final long HOST_FIRST_MS = 30_000;
    private static final JSONObject LINES = PodraceTableHost.loadLines();
    private static final List<PodraceRacers.Racer> ALL = new ArrayList<>(PodraceRacers.get().all());

    /** GRID: people line up. DRAW: the lights, or the last pit stops are being shown. PITS: everybody chooses. */
    public enum Phase {GRID, DRAW, PITS, OVER}

    /**
     * Who drives for the house when the pilot of a Podracer is in the race already: others whom the cards know from the
     * races and the betting around them, or as pilots. They have no lines and keep quiet.
     */
    static final Map<String, String> STAND_INS = Map.of("anakin", "Graxol Kelvyyn", "sebulba", "Dengar", "teemto", "Griff Mirtong", "dud", "BoShek", "ben", "Yade M'rak");
    static final List<String> MORE_STAND_INS = List.of("Djas Puhr", "Yotts Orren", "Lathe", "Gamall Wironicc", "Rachalt Hyst", "Daroe", "Jawa", "Pit Droid");

    /** Stands for the clock in the steps. No name holds a "!". */
    static final String CLOCK = "!clock";

    static final class Seat {
        final int number;
        /** The person, or what the house's racer is called. */
        String name;
        boolean house;
        PodraceRacers.Racer racer;
        long seen;
        int missed;
        /** Left after the race: not in the next one. */
        boolean gone;
        Map<String, Object> says;

        Seat(int number, String name, boolean house, PodraceRacers.Racer racer, long now) {
            this.number = number;
            this.name = name;
            this.house = house;
            this.racer = racer;
            seen = now;
        }

        boolean isPerson() {
            return !house && !gone;
        }
    }

    /** Somebody who watches until the next race. */
    private static final class Waiting {
        final String name;
        PodraceRacers.Racer racer;
        long seen;

        Waiting(String name, PodraceRacers.Racer racer, long now) {
            this.name = name;
            this.racer = racer;
            seen = now;
        }
    }

    private final String _code;
    private final boolean _open;
    private final long _began;
    private final Random _random, _talk;
    private final Seat[] _seats = new Seat[SEATS];
    private final Map<String, Waiting> _waiting = new LinkedHashMap<>();
    private final List<CrowdRecords.Played> _left = new ArrayList<>();
    /** What each seat is called in the race; the same map the race writes its texts with. */
    private final Map<Integer, String> _names = new HashMap<>();
    /** The paint that somebody bought for their Podracer (#2003): name to item. Only for the eye, and only those who have one. */
    private final Map<String, String> _paints = new LinkedHashMap<>();
    private String _host;
    /** The race total to beat, and that of the next race. */
    private int _target, _nextTarget;
    private Phase _phase = Phase.GRID;
    private RaceField _field;
    private HouseRacer _house;
    /** When the next leg starts, when the pits open, and since when the race is over. */
    private long _next, _opens, _ended;
    private long _lastPerson, _at;
    private int _version = 1, _framed;
    private Keeper _keeper;

    /**
     * @param open   listed for everybody, not only for those with the link
     * @param racer  the host's Podracer
     * @param house  how many racers of the house line up too
     * @param target the race total to beat
     */
    RaceTable(String code, boolean open, String host, String racer, int house, int target, Random random, long now) {
        _code = code;
        _open = open;
        _host = host;
        _target = target == PodraceTable.LONG_RACE ? target : PodraceTable.BOONTA_EVE;
        _nextTarget = _target;
        _random = random;
        _talk = new Random(random.nextLong());
        _began = _lastPerson = _at = now;
        PodraceRacers.Racer mine = PodraceRacers.get().byId(racer);
        _seats[0] = new Seat(0, host, false, mine != null ? mine : ALL.get(0), now);
        for (int i = 1; i <= Math.max(1, Math.min(SEATS - 1, house)); i++)
            _seats[i] = new Seat(i, "", true, ALL.get(0), now);
        dressTheHouse();
    }

    @Override
    public String code() {
        return _code;
    }

    public boolean isOpen() {
        return _open;
    }

    public synchronized String host() {
        return _host;
    }

    public synchronized Phase phase() {
        return _phase;
    }

    /** The leg that is raced, from 1; 0 before the first. */
    public synchronized int leg() {
        return _field == null ? 0 : _field.leg();
    }

    /** What is different in every race at the same link: when it began. */
    public long race() {
        return _began;
    }

    public synchronized int target() {
        return _target;
    }

    synchronized boolean isNextLong() {
        return _nextTarget == PodraceTable.LONG_RACE;
    }

    /** The host's picture, for the list of free seats. */
    public synchronized String portrait() {
        Seat seat = seatOf(_host);
        return "images/podrace/pod-" + (seat != null ? seat.racer : ALL.get(0)).getId() + ".webp";
    }

    // ---- the record

    @Override
    public synchronized void keepIn(Keeper keeper) {
        _keeper = keeper;
    }

    private void kept(String who, String what, long now) {
        _at = now;
        if (_keeper != null)
            _keeper.played(this, who, what + " " + now);
    }

    @Override
    public synchronized void again(String who, String what) {
        String[] words = what.split(" ");
        long now = Long.parseLong(words[words.length - 1]);
        int version = _version;
        boolean done = true;
        switch (words[0]) {
            case "tick" -> {
                moveOn(now);
                done = _version != version;
            }
            case "back" -> back(now);
            case "sit" -> done = sit(who, now);
            case "leave" -> {
                done = isHere(who);
                leave(who, now);
            }
            case "racer" -> done = racer(who, words[1], now);
            case "paint" -> done = paint(who, words.length > 2 ? words[1] : "", now);
            case "long" -> done = length(who, Boolean.parseBoolean(words[1]), now);
            case "come" -> done = house(who, true, now);
            case "go" -> done = house(who, false, now);
            case "start" -> done = start(who, now);
            case "pit" -> done = pit(who, Integer.parseInt(words[1]), "-".equals(words[2]) ? null : Integer.valueOf(words[2]), now);
            default -> throw new IllegalStateException("Nobody knows the step " + what);
        }
        if (!done)
            throw new IllegalStateException(who + " can't do this now: " + what);
        _at = now;
    }

    @Override
    public synchronized void back(long now) {
        if (_phase == Phase.DRAW)
            _next = now + SHOW_MS;
        else if (_phase == Phase.PITS)
            _opens = now;
        for (Seat seat : _seats)
            if (seat != null)
                seat.seen = now;
        for (Waiting waiting : _waiting.values())
            waiting.seen = now;
        _lastPerson = now;
        changed();
        kept(CLOCK, "back", now);
    }

    @Override
    public synchronized String hash() {
        StringBuilder text = new StringBuilder().append(_phase).append(' ').append(_host).append(' ').append(_target).append(' ').append(_nextTarget).append(' ').append(_waiting.keySet()).append('\n');
        for (Seat seat : _seats)
            if (seat != null)
                text.append(seat.number).append(' ').append(seat.name).append(' ').append(seat.house).append(' ').append(seat.racer.getId()).append(' ').append(seat.missed).append('\n');
        if (_field != null) {
            text.append(_field.leg());
            for (Racer racer : _field.racers()) {
                text.append('\n').append(racer.seat).append(racer.damaged).append(racer.noDraw).append(racer.pitStop).append(racer.choice).append(racer.target).append(racer.lap);
                for (List<Card> pile : List.of(racer.reserve, racer.force, racer.used, racer.lost, racer.hand, racer.destinies)) {
                    text.append(" |");
                    pile.forEach(card -> text.append(' ').append(card.id()));
                }
            }
        }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.toString().getBytes(StandardCharsets.UTF_8)), 0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public synchronized Map<String, Object> frame() {
        Map<String, Object> view = look(null, null, _framed, _at);
        _framed = _field == null ? 0 : _field.events().size();
        for (String mine : List.of("me", "waiting", "viewer", "seconds"))
            view.remove(mine);
        Map<String, Object> own = new LinkedHashMap<>();
        for (Seat seat : _seats)
            if (seat != null)
                own.put(String.valueOf(seat.number), _field == null ? Map.of() : own(_field.racer(seat.number)));
        Map<String, Object> frame = new LinkedHashMap<>();
        frame.put("at", _at);
        frame.put("view", view);
        frame.put("own", own);
        return frame;
    }

    /** Whether the race came to its finish. */
    synchronized boolean isOver() {
        return _field != null && _field.isOver();
    }

    /** Everybody who raced: by place, and behind them who left before the end. */
    synchronized List<CrowdRecords.Played> played() {
        List<CrowdRecords.Played> played = new ArrayList<>();
        if (_field == null)
            return played;
        for (Racer racer : _field.order()) {
            Seat seat = _seats[racer.seat];
            played.add(new CrowdRecords.Played(seat.name, seat.house, racer.sheet.getName(), racer.place, null));
        }
        played.addAll(_left);
        return played;
    }

    // ---- coming and going

    /** Lines this person up, or lets them watch until the next race. False when there is no seat left. */
    public synchronized boolean sit(String name, long now) {
        Seat mine = seatOf(name);
        if (mine != null || _waiting.containsKey(name)) {
            if (mine != null)
                mine.seen = now;
            else
                _waiting.get(name).seen = now;
            return true;
        }
        if (!hasRoom())
            return false;
        PodraceRacers.Racer racer = leastUsed();
        if (_phase != Phase.GRID)
            _waiting.put(name, new Waiting(name, racer, now));
        else {
            int free = -1;
            for (int i = SEATS - 1; i >= 0; i--)
                if (_seats[i] == null)
                    free = i;
            // the house makes room first, so that the field does not grow by itself
            for (int i = SEATS - 1; i >= 0; i--)
                if (_seats[i] != null && _seats[i].house)
                    free = i;
            _seats[free] = new Seat(free, name, false, racer, now);
            dressTheHouse();
        }
        if (_host == null)
            _host = name;
        _lastPerson = now;
        changed();
        kept(name, "sit", now);
        return true;
    }

    /** Leaves. In a race the Podracer goes on without them: a racer of the house takes over. */
    public synchronized void leave(String name, long now) {
        Seat seat = seatOf(name);
        if (seat == null && _waiting.remove(name) == null)
            return;
        if (seat != null)
            getUp(seat);
        if (name.equals(_host)) {
            _host = null;
            for (Seat other : _seats)
                if (_host == null && other != null && other.isPerson())
                    _host = other.name;
            if (_host == null && !_waiting.isEmpty())
                _host = _waiting.keySet().iterator().next();
        }
        changed();
        kept(name, "leave", now);
    }

    private void getUp(Seat seat) {
        if (_phase == Phase.OVER) {
            seat.gone = true;
            return;
        }
        if (_phase != Phase.GRID)
            _left.add(new CrowdRecords.Played(seat.name, false, seat.racer.getName(), _field.racers().size(), "Left the race"));
        seat.house = true;
        seat.missed = 0;
        if (_phase == Phase.GRID)
            dressTheHouse();
        else {
            seat.name = "";
            seat.name = houseName(seat);
            _names.put(seat.number, seat.name);
            if (_phase == Phase.PITS && _field.racer(seat.number).choice == null)
                _house.choose(_field.racer(seat.number));
        }
    }

    /** The host asks a racer of the house to the grid, or sends one away; two Podracers are the least. */
    public synchronized boolean house(String name, boolean come, long now) {
        if (!name.equals(_host) || _phase != Phase.GRID)
            return false;
        int at = -1, racers = 0;
        for (int i = 0; i < SEATS; i++) {
            if (_seats[i] != null)
                racers++;
            if (come ? _seats[i] == null && at < 0 : _seats[i] != null && _seats[i].house)
                at = i;
        }
        if (at < 0 || !come && racers <= 2)
            return false;
        _seats[at] = come ? new Seat(at, "", true, ALL.get(0), now) : null;
        dressTheHouse();
        changed();
        kept(name, come ? "come" : "go", now);
        return true;
    }

    /** This person takes another Podracer: on the grid for this race, else for the next one. */
    public synchronized boolean racer(String name, String id, long now) {
        PodraceRacers.Racer racer = PodraceRacers.get().byId(id);
        Seat seat = seatOf(name);
        if (racer == null || !isHere(name) || seat != null && _phase != Phase.GRID && _phase != Phase.OVER)
            return false;
        if (seat != null)
            seat.racer = racer;
        else
            _waiting.get(name).racer = racer;
        dressTheHouse();
        changed();
        kept(name, "racer " + racer.getId(), now);
        return true;
    }

    /** The paint that this person's Podracers have from now on; "" is none. False when that is nothing new. */
    public synchronized boolean paint(String name, String paint, long now) {
        if (!isHere(name) || paint.equals(paintOf(name)))
            return false;
        if (paint.isEmpty())
            _paints.remove(name);
        else
            _paints.put(name, paint);
        changed();
        kept(name, paint.isEmpty() ? "paint" : "paint " + paint, now);
        return true;
    }

    synchronized String paintOf(String name) {
        return _paints.getOrDefault(name, "");
    }

    /** The host chooses between Boonta Eve Podrace and the long race, for this race on the grid, else for the next one. */
    public synchronized boolean length(String name, boolean longRace, long now) {
        if (!name.equals(_host) || _phase != Phase.GRID && _phase != Phase.OVER)
            return false;
        _nextTarget = longRace ? PodraceTable.LONG_RACE : PodraceTable.BOONTA_EVE;
        if (_phase == Phase.GRID)
            _target = _nextTarget;
        changed();
        kept(name, "long " + longRace, now);
        return true;
    }

    public synchronized boolean start(String name, long now) {
        if (!name.equals(_host) || _phase != Phase.GRID)
            return false;
        Map<Integer, PodraceRacers.Racer> racers = new LinkedHashMap<>();
        for (Seat seat : _seats)
            if (seat != null) {
                racers.put(seat.number, seat.racer);
                _names.put(seat.number, seat.name);
            }
        _field = new RaceField(racers, _names, _target, _random);
        _house = new HouseRacer(_field, _target, new Random(_random.nextLong()));
        _phase = Phase.DRAW;
        _next = now + LIGHTS_MS;
        say(List.of("grid"), housesSeats(), now);
        changed();
        kept(name, "start", now);
        return true;
    }

    /** Racers of the house take the Podracers there are the fewest of, and get the names that go with them. */
    private void dressTheHouse() {
        if (_phase != Phase.GRID)
            return;
        for (Seat seat : _seats)
            if (seat != null && seat.house)
                seat.racer = null;
        for (Seat seat : _seats)
            if (seat != null && seat.house) {
                seat.racer = leastUsed();
                seat.name = "";
                seat.name = houseName(seat);
            }
    }

    private PodraceRacers.Racer leastUsed() {
        PodraceRacers.Racer best = null;
        int least = Integer.MAX_VALUE;
        for (PodraceRacers.Racer racer : ALL) {
            int used = 0;
            for (Seat seat : _seats)
                if (seat != null && seat.racer == racer)
                    used++;
            if (used < least) {
                least = used;
                best = racer;
            }
        }
        return best;
    }

    /** The Podracer's own pilot, or somebody else when that one is in the race: no two are called the same. */
    private String houseName(Seat seat) {
        List<String> names = new ArrayList<>(List.of(seat.racer.getName(), STAND_INS.get(seat.racer.getId())));
        names.addAll(MORE_STAND_INS);
        for (Seat other : _seats)
            if (other != null && other != seat)
                names.remove(other.name);
        names.removeAll(_waiting.keySet());
        return names.get(0);
    }

    private Seat seatOf(String name) {
        for (Seat seat : _seats)
            if (seat != null && seat.isPerson() && seat.name.equals(name))
                return seat;
        return null;
    }

    /** Whether this person has a seat or waits for one. */
    public synchronized boolean isHere(String name) {
        return seatOf(name) != null || _waiting.containsKey(name);
    }

    public synchronized int people() {
        int people = _waiting.size();
        for (Seat seat : _seats)
            if (seat != null && seat.isPerson())
                people++;
        return people;
    }

    public synchronized boolean hasRoom() {
        return people() < SEATS;
    }

    public synchronized boolean isDeserted(long now) {
        return people() == 0 && now - _lastPerson > AWAY_MS;
    }

    /** Whether this person may start the next race now. */
    synchronized boolean mayGoAgain(String name, long now) {
        return _phase == Phase.OVER && isHere(name) && (name.equals(_host) || now - _ended > HOST_FIRST_MS);
    }

    /** Who is in the next race, and with which Podracer: the host first. */
    synchronized Map<String, String> nextRacers() {
        Map<String, String> next = new LinkedHashMap<>();
        Seat host = seatOf(_host);
        next.put(_host, host != null ? host.racer.getId() : _waiting.get(_host).racer.getId());
        for (Seat seat : _seats)
            if (seat != null && seat.isPerson())
                next.putIfAbsent(seat.name, seat.racer.getId());
        for (Waiting waiting : _waiting.values())
            next.putIfAbsent(waiting.name, waiting.racer.getId());
        return next;
    }

    /** How many lined up for this race. */
    synchronized int size() {
        int size = 0;
        for (Seat seat : _seats)
            if (seat != null)
                size++;
        return size;
    }

    // ---- the race

    /**
     * What somebody does in the pits; until they close they may think again.
     * @param option the number of the option they were offered, or -1 for no pit stop
     */
    public synchronized boolean pit(String name, int option, Integer target, long now) {
        Seat seat = seatOf(name);
        if (seat == null || _phase != Phase.PITS || !_field.choose(_field.racer(seat.number), option, target))
            return false;
        seat.missed = 0;
        changed();
        kept(name, "pit " + option + " " + (target == null ? "-" : target), now);
        return true;
    }

    /** Moves the table on to this moment. */
    public synchronized void tick(long now) {
        List<String> away = new ArrayList<>();
        for (Seat seat : _seats)
            if (seat != null && seat.isPerson() && now - seat.seen > AWAY_MS)
                away.add(seat.name);
        for (Waiting waiting : _waiting.values())
            if (now - waiting.seen > AWAY_MS)
                away.add(waiting.name);
        for (String name : away)
            leave(name, now);
        if (people() == 0)
            return; // the house does not race against itself
        _lastPerson = now;
        int version = _version;
        moveOn(now);
        if (_version != version)
            kept(CLOCK, "tick", now);
    }

    private void moveOn(long now) {
        if (_phase == Phase.DRAW && now >= _next) {
            _field.race();
            for (Seat seat : _seats)
                if (seat != null && seat.house)
                    _house.choose(_field.racer(seat.number));
            _phase = Phase.PITS;
            _opens = now + DRAWS_MS;
            talkAboutTheDraws(now);
            changed();
        } else if (_phase == Phase.PITS && now >= closing(now)) {
            for (Seat seat : _seats)
                if (seat != null && !seat.house)
                    seat.missed = _field.racer(seat.number).choice == null ? seat.missed + 1 : 0;
            int before = _field.events().size();
            _field.pits();
            List<Map<String, Object>> shown = _field.events().subList(before, _field.events().size());
            talkAboutThePits(shown, now);
            if (_field.isOver()) {
                _phase = Phase.OVER;
                _ended = now;
            } else {
                _phase = Phase.DRAW;
                _next = now + SHOW_MS + Math.min(SHOW_MOST_MS, SHOW_PIT_MS * shown.size());
            }
            changed();
        }
    }

    /** When the pits close: as soon as everybody who is waited for has chosen, or when their time is up. */
    private long closing(long now) {
        boolean anybody = false, awake = false;
        for (Seat seat : _seats)
            if (seat != null && !seat.house) {
                boolean waits = _field.racer(seat.number).choice == null;
                awake |= seat.missed < MOST_MISSED;
                anybody |= waits && seat.missed < MOST_MISSED;
            }
        return anybody ? _opens + PITS_MS : awake ? Math.min(now, _opens) : _opens + ASLEEP_MS;
    }

    // ---- what the house's racers say

    /** Whether the house's racer here is the Podracer's own pilot, who has something to say. */
    private static boolean isPilot(Seat seat) {
        return seat != null && seat.house && seat.name.equals(seat.racer.getName());
    }

    private List<Seat> housesSeats() {
        List<Seat> seats = new ArrayList<>();
        for (Seat seat : _seats)
            if (isPilot(seat))
                seats.add(seat);
        return seats;
    }

    @SuppressWarnings("unchecked")
    private void talkAboutTheDraws(long now) {
        if (_talk.nextInt(3) == 0) {
            hush();
            return;
        }
        List<Seat> big = new ArrayList<>(), bad = new ArrayList<>();
        for (Map<String, Object> draw : (List<Map<String, Object>>) _field.events().get(_field.events().size() - 1).get("draws")) {
            Seat seat = _seats[(int) draw.get("seat")];
            if (isPilot(seat) && (int) draw.get("sum") >= 8)
                big.add(seat);
            else if (isPilot(seat) && (int) draw.get("sum") <= 3 && !((List<?>) draw.get("cards")).isEmpty())
                bad.add(seat);
        }
        boolean happy = bad.isEmpty() || !big.isEmpty() && _talk.nextBoolean();
        say(List.of(happy ? "bigDraw" : "badDraw"), happy ? big : bad, now);
    }

    private void talkAboutThePits(List<Map<String, Object>> shown, long now) {
        if (_field.isOver()) {
            List<Racer> order = _field.order();
            Seat winner = _seats[order.get(0).seat], last = _seats[order.get(order.size() - 1).seat];
            say(List.of(isPilot(winner) ? "win" : "lose"), isPilot(winner) ? List.of(winner) : isPilot(last) ? List.of(last) : housesSeats(), now);
            return;
        }
        for (Map<String, Object> event : shown)
            if (List.of("hit", "done").contains(String.valueOf(event.get("result"))) && event.containsKey("target") && _talk.nextInt(3) > 0) {
                Seat by = _seats[(int) event.get("seat")], on = _seats[(int) event.get("target")];
                Seat speaker = isPilot(on) && (!isPilot(by) || _talk.nextBoolean()) ? on : by;
                if (isPilot(speaker)) {
                    say(speaker == by ? List.of("hit") : _field.racer(on.number).damaged ? List.of("damaged", "gotHit") : List.of("gotHit"), List.of(speaker), now);
                    return;
                }
            }
        hush();
    }

    private void hush() {
        for (Seat seat : _seats)
            if (seat != null)
                seat.says = null;
    }

    /** One of these says one of their lines for one of these events, and everybody else is quiet. */
    private void say(List<String> events, List<Seat> seats, long now) {
        hush();
        if (seats.isEmpty())
            return;
        Seat seat = seats.get(_talk.nextInt(seats.size()));
        JSONObject racers = LINES.getJSONObject("racers"), mine = racers == null ? null : racers.getJSONObject(seat.racer.getId());
        JSONArray lines = mine == null ? null : mine.getJSONArray(events.get(_talk.nextInt(events.size())));
        if (lines == null || lines.isEmpty())
            return;
        seat.says = new LinkedHashMap<>(lines.getJSONObject(_talk.nextInt(lines.size())));
        seat.says.put("at", now);
    }

    // ---- what the page shows

    private void changed() {
        _version++;
    }

    /**
     * The race as this person sees it; asking also keeps their seat.
     * @param since the last event the page has: only what came after it is sent
     */
    public synchronized Map<String, Object> view(String viewer, int since, long now) {
        Seat mine = seatOf(viewer);
        if (mine != null)
            mine.seen = now;
        else if (_waiting.containsKey(viewer))
            _waiting.get(viewer).seen = now;
        tick(now);
        return look(seatOf(viewer), viewer, since, now);
    }

    private Map<String, Object> look(Seat mine, String viewer, int since, long now) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("code", _code);
        view.put("race", _began);
        view.put("version", _version);
        view.put("open", _open);
        view.put("host", _host);
        view.put("viewer", viewer);
        view.put("me", mine != null ? mine.number : null);
        Waiting waits = viewer == null ? null : _waiting.get(viewer);
        view.put("waiting", waits == null ? null : waits.racer.getId());
        view.put("phase", _phase.name().toLowerCase(Locale.ROOT));
        view.put("target", _target);
        view.put("nextTarget", _nextTarget);
        view.put("leg", _field == null ? 0 : _field.leg());
        if (_phase == Phase.PITS)
            view.put("seconds", Math.max(0, Math.min(PITS_MS, _opens + PITS_MS - now)) / 1000.0);
        if (_phase == Phase.OVER && viewer != null)
            view.put("mayGo", mayGoAgain(viewer, now));
        view.put("coming", _waiting.keySet().stream().map(name -> Map.of("name", name)).toList());
        List<Map<String, Object>> seats = new ArrayList<>();
        for (Seat seat : _seats)
            if (seat != null)
                seats.add(seat(seat, seat == mine, now));
        view.put("seats", seats);
        List<Map<String, Object>> events = _field == null ? List.of() : _field.events();
        view.put("events", new ArrayList<>(events.subList(Math.max(0, Math.min(since, events.size())), events.size())));
        return view;
    }

    private Map<String, Object> seat(Seat seat, boolean mine, long now) {
        Racer racer = _field == null ? null : _field.racer(seat.number);
        // after the race somebody may have chosen another Podracer for the next one: here it is the one they raced
        PodraceRacers.Racer sheet = racer != null ? racer.sheet : seat.racer;
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("seat", seat.number);
        s.put("name", seat.name);
        s.put("house", seat.house);
        s.put("gone", seat.gone);
        s.put("racerId", sheet.getId());
        s.put("racer", sheet.getName());
        s.put("side", sheet.getSide());
        s.put("bonusText", sheet.getBonusText());
        s.put("next", seat.racer.getId());
        s.putAll(sheet.pictures());
        if (seat.house && !isPilot(seat))
            s.remove("pilot"); // that is somebody else's face
        if (!seat.house && _paints.containsKey(seat.name))
            s.put("paint", _paints.get(seat.name));
        s.put("podracer", Map.of("cardId", seat.number, "blueprintId", sheet.getPodracer(), "title", RaceCards.title(sheet.getPodracer())));
        if (racer != null) {
            s.put("total", racer.total());
            s.put("force", racer.force.size());
            s.put("lap", _field.lapOf(racer.total()));
            s.put("damaged", racer.damaged);
            s.put("noDraw", racer.noDraw);
            s.put("place", racer.place);
            s.put("ready", _phase == Phase.PITS && (seat.house || racer.choice != null));
            s.put("asleep", !seat.house && seat.missed >= MOST_MISSED);
            List<Map<String, Object>> destinies = new ArrayList<>();
            for (Card card : racer.destinies)
                destinies.add(RaceField.shown(card, racer));
            s.put("destinies", destinies);
            s.put("handCount", racer.hand.size());
            if (mine)
                s.putAll(own(racer));
        }
        if (seat.says != null && now - (long) seat.says.get("at") < SAYS_MS)
            s.put("says", Map.of("say", seat.says.get("say"), "means", seat.says.getOrDefault("means", ""), "mood", seat.says.getOrDefault("mood", "neutral")));
        return s;
    }

    /** What only the one who sits here may know. */
    private Map<String, Object> own(Racer racer) {
        Map<String, Object> own = new LinkedHashMap<>();
        List<Map<String, Object>> hand = new ArrayList<>();
        List<Card> cards = new ArrayList<>(racer.hand);
        cards.sort(Comparator.comparing((Card card) -> card.pit() == null));
        for (Card card : cards) {
            Map<String, Object> c = RaceField.shown(card, null);
            c.put("short", card.pit() != null ? text(card.pit()) : "No racing text." + ("LIGHT".equals(racer.sheet.getSide()) ? " Podrace Prep or Either Way, You Win can race it." : ""));
            c.put("cost", card.pit() != null ? card.pit().getCost() : null);
            hand.add(c);
        }
        own.put("hand", hand);
        own.put("note", racer.note);
        List<Map<String, Object>> options = new ArrayList<>();
        for (int i = 0; i < racer.options.size(); i++) {
            Option option = racer.options.get(i);
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("index", i);
            o.put("action", option.action());
            o.put("label", option.label());
            o.put("detail", option.detail());
            o.put("cost", option.cost());
            o.put("card", option.card() != null ? RaceField.shown(option.card(), null) : null);
            o.put("with", option.with() != null ? RaceField.shown(option.with(), racer) : null);
            List<Map<String, Object>> targets = new ArrayList<>();
            option.targets().forEach((seat, hint) -> targets.add(Map.of("seat", seat, "hint", hint)));
            o.put("targets", targets);
            options.add(o);
        }
        own.put("options", options);
        own.put("choice", racer.choice);
        own.put("target", racer.target);
        List<Map<String, Object>> seen = new ArrayList<>();
        Card best = racer.seen.isEmpty() ? null : Collections.max(racer.seen, Comparator.comparing(Card::destiny));
        for (Card card : racer.seen) {
            Map<String, Object> c = RaceField.shown(card, racer);
            c.put("kept", card == best);
            seen.add(c);
        }
        own.put("seen", seen);
        return own;
    }

    /** What a pit card does here, in so few words that all of it stands beside the card. */
    private static String text(PitCard card) {
        return switch (card) {
            case PIT_DROID -> "Lose your top race destiny and draw another. Or use 1 Force: 'repair'.";
            case HIT_RACER -> "Somebody within 4 of you. Destiny hits: 'damaged', and no race destiny next leg.";
            case PIT_CREWS, LOSING_TRACK -> "Destiny hits: somebody is 'damaged'. Or use 1 Force: 'repair'.";
            case PODRACER_COLLISION -> "One of somebody's race destinies, at random, goes back to hand.";
            case START_YOUR_ENGINES -> "The highest of your next 3 cards stays on top. The others are lost.";
            case TUSKEN_RAIDER -> "Destiny over 3: what somebody placed this leg goes back to hand.";
            case A_STEP_BACKWARD -> "Every Podracer loses its top race destiny, yours too.";
            case NECK_AND_NECK -> "Somebody less than 4 apart from you draws no race destiny next leg.";
            case PODRACE_PREP -> "Next leg, race a card from your hand instead of drawing.";
            case TOO_CLOSE_FOR_COMFORT -> "Cancels the next Hit Racer or Podracer Collision on you, by itself.";
            case EITHER_WAY_YOU_WIN -> "Exchange a card in hand with your lowest race destiny.";
            case PODRACER_BAY -> "Exchange your top race destiny with the top card of your Lost Pile.";
        };
    }

    /** For the tests. */
    synchronized RaceField field() {
        return _field;
    }

    synchronized Seat[] seats() {
        return _seats;
    }
}
